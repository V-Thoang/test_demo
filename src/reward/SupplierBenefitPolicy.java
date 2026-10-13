package reward;

import enums.CustomerType;
import model.Customer;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Chính sách ưu đãi dành cho nhà cung cấp phế liệu.
 *
 * Hỗ trợ:
 * 1. Chính sách mặc định theo CustomerType (REGULAR/VIP/AGENCY).
 * 2. Chính sách ghi đè theo customerId; chính sách cá nhân luôn được ưu tiên.
 * 3. Thưởng theo tỷ lệ tổng tiền phế liệu hoặc theo khối lượng (VNĐ/kg).
 *
 * Các chính sách chỉ là cấu hình trong bộ nhớ. Khi áp dụng cho PurchaseOrder,
 * kết quả ưu đãi được chụp lại trên phiếu để việc in lại hóa đơn không đổi theo
 * những lần chỉnh sửa chính sách về sau.
 */
public final class SupplierBenefitPolicy {
    public enum BenefitType {
        PERCENTAGE,
        PER_KILOGRAM
    }

    private final Map<CustomerType, BenefitRule> typeRules = new EnumMap<>(CustomerType.class);
    private final Map<String, BenefitRule> customerRules = new HashMap<>();

    public void setTypePercentagePolicy(CustomerType type, String name, double rate) {
        requireCustomerType(type);
        typeRules.put(type, BenefitRule.percentage(name, rate));
    }

    public void setTypePerKilogramPolicy(CustomerType type, String name, double amountPerKg) {
        requireCustomerType(type);
        typeRules.put(type, BenefitRule.perKilogram(name, amountPerKg));
    }

    public void setCustomerPercentagePolicy(String customerId, String name, double rate) {
        customerRules.put(normalizeCustomerId(customerId), BenefitRule.percentage(name, rate));
    }

    public void setCustomerPerKilogramPolicy(String customerId, String name, double amountPerKg) {
        customerRules.put(normalizeCustomerId(customerId), BenefitRule.perKilogram(name, amountPerKg));
    }

    public void removeCustomerPolicy(String customerId) {
        customerRules.remove(normalizeCustomerId(customerId));
    }

    /**
     * Đánh giá chính sách áp dụng cho một nhà cung cấp.
     * Ưu đãi theo mã khách hàng được ưu tiên hơn ưu đãi theo loại khách hàng.
     * Khách vãng lai hoặc chưa được cấu hình chính sách sẽ không được tự động thưởng.
     */
    public BenefitResult evaluate(Customer customer, double totalWeightKg, double baseAmount) {
        validateNonNegativeFinite(totalWeightKg, "Tổng khối lượng");
        validateNonNegativeFinite(baseAmount, "Tổng tiền phế liệu");

        if (customer == null) {
            return BenefitResult.none(
                    "Không áp dụng cho khách vãng lai",
                    "Khách vãng lai không có hồ sơ để tra chính sách");
        }

        BenefitRule rule = customerRules.get(customer.getCustomerId());
        if (rule != null) {
            return rule.toResult(totalWeightKg, baseAmount,
                    "Ưu đãi riêng theo mã nhà cung cấp " + customer.getCustomerId());
        }

        rule = typeRules.get(customer.getCustomerType());
        if (rule != null) {
            return rule.toResult(totalWeightKg, baseAmount,
                    "Ưu đãi theo loại nhà cung cấp " + customer.getCustomerType());
        }

        return BenefitResult.none(
                "Không áp dụng ưu đãi",
                "Chưa cấu hình chính sách cho nhà cung cấp này");
    }

    private static void requireCustomerType(CustomerType type) {
        if (type == null) {
            throw new IllegalArgumentException("Loại nhà cung cấp không được null.");
        }
    }

    private static String normalizeCustomerId(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã nhà cung cấp không được để trống.");
        }
        return customerId.trim();
    }

    private static String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên chính sách không được để trống.");
        }
        return name.trim();
    }

    private static void validateNonNegativeFinite(double value, String label) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(label + " phải là số hữu hạn không âm.");
        }
    }

    private static final class BenefitRule {
        private final String name;
        private final BenefitType type;
        private final double value;

        private BenefitRule(String name, BenefitType type, double value) {
            this.name = normalizeName(name);
            this.type = type;
            if (!Double.isFinite(value) || value < 0
                    || (type == BenefitType.PERCENTAGE && value > 1)) {
                throw new IllegalArgumentException(type == BenefitType.PERCENTAGE
                        ? "Tỷ lệ thưởng phải nằm trong khoảng từ 0 đến 1."
                        : "Mức thưởng theo kg phải là số hữu hạn không âm.");
            }
            this.value = value;
        }

        static BenefitRule percentage(String name, double rate) {
            return new BenefitRule(name, BenefitType.PERCENTAGE, rate);
        }

        static BenefitRule perKilogram(String name, double amountPerKg) {
            return new BenefitRule(name, BenefitType.PER_KILOGRAM, amountPerKg);
        }

        BenefitResult toResult(double weightKg, double baseAmount, String source) {
            double rawAmount = type == BenefitType.PERCENTAGE
                    ? baseAmount * value
                    : weightKg * value;
            double roundedAmount = Math.round(rawAmount);

            String calculation = type == BenefitType.PERCENTAGE
                    ? String.format("%.2f%% × tổng tiền phế liệu", value * 100)
                    : String.format("%.2f VNĐ/kg × %.2f kg", value, weightKg);

            return new BenefitResult(name, source, calculation, type, value,
                    baseAmount, weightKg, roundedAmount);
        }
    }

    /** Kết quả ưu đãi bất biến được lưu vào PurchaseOrder. */
    public static final class BenefitResult {
        private final String policyName;
        private final String policySource;
        private final String calculationDescription;
        private final BenefitType benefitType;
        private final double configuredValue;
        private final double baseAmount;
        private final double totalWeightKg;
        private final double bonusAmount;

        private BenefitResult(String policyName, String policySource,
                              String calculationDescription, BenefitType benefitType,
                              double configuredValue, double baseAmount,
                              double totalWeightKg, double bonusAmount) {
            this.policyName = policyName;
            this.policySource = policySource;
            this.calculationDescription = calculationDescription;
            this.benefitType = benefitType;
            this.configuredValue = configuredValue;
            this.baseAmount = baseAmount;
            this.totalWeightKg = totalWeightKg;
            this.bonusAmount = bonusAmount;
        }

        private static BenefitResult none(String policyName, String source) {
            return new BenefitResult(policyName, source, "Không có tiền thưởng",
                    null, 0, 0, 0, 0);
        }

        public String getPolicyName() { return policyName; }
        public String getPolicySource() { return policySource; }
        public String getCalculationDescription() { return calculationDescription; }
        public BenefitType getBenefitType() { return benefitType; }
        public double getConfiguredValue() { return configuredValue; }
        public double getBaseAmount() { return baseAmount; }
        public double getTotalWeightKg() { return totalWeightKg; }
        public double getBonusAmount() { return bonusAmount; }
    }
}
