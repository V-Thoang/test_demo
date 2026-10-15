package manager;

import enums.CustomerType;
import model.Customer;
import model.PlasticScrap;
import model.PaperScrap;
import model.MetalScrap;
import model.EWasteScrap;
import model.PurchaseOrder;
import model.ScrapItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.stream.Collectors;

/** Mười truy vấn dùng Stream API và Lambda. */
public class CustomerQueries {
    private final List<Customer> customers;
    private final List<PurchaseOrder> purchaseOrders;

    public CustomerQueries(List<Customer> customers, List<PurchaseOrder> purchaseOrders) {
        this.customers = customers == null ? new ArrayList<>() : new ArrayList<>(customers);
        this.purchaseOrders = purchaseOrders == null ? new ArrayList<>() : new ArrayList<>(purchaseOrders);
    }

    // 1. Tìm theo mã khách hàng.
    public List<Customer> findByCustomerId(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) return new ArrayList<>();
        String id = customerId.trim();
        return customers.stream()
                .filter(c -> c != null && c.getCustomerId().equalsIgnoreCase(id))
                .collect(Collectors.toList());
    }

    // 2. Tìm theo số điện thoại đăng ký.
    public List<Customer> findByPhone(String phone) {
        if (phone == null) return new ArrayList<>();
        String value = phone.trim();
        return customers.stream()
                .filter(c -> c != null && c.getPhone() != null && c.getPhone().equals(value))
                .collect(Collectors.toList());
    }

    // 3. Tìm tên gần đúng.
    public List<Customer> findByName(String nameKeyword) {
        if (nameKeyword == null || nameKeyword.trim().isEmpty()) return new ArrayList<>();
        String keyword = nameKeyword.trim().toLowerCase(Locale.ROOT);
        return customers.stream()
                .filter(c -> c != null && c.getName() != null
                        && c.getName().toLowerCase(Locale.ROOT).contains(keyword))
                .collect(Collectors.toList());
    }

    // 4. Lấy tất cả khách hàng.
    public List<Customer> getAllCustomers() {
        return customers.stream().filter(c -> c != null).collect(Collectors.toList());
    }

    // 5. Lọc theo loại khách hàng.
    public List<Customer> findByCustomerType(CustomerType customerType) {
        if (customerType == null) return new ArrayList<>();
        return customers.stream()
                .filter(c -> c != null && c.getCustomerType() == customerType)
                .collect(Collectors.toList());
    }

    // 6. Khách hàng có mặt hàng nhựa nặng hơn minKg; loại khách trùng theo mã.
    public List<Customer> findCustomersSellingPlasticOver(double minKg) {
        Map<String, Customer> matched = new LinkedHashMap<>();
        purchaseOrders.stream()
                .filter(o -> o != null && o.getCustomer() != null && o.getItems() != null)
                .filter(o -> o.getItems().stream().anyMatch(i -> i != null
                        && i.getItem() instanceof PlasticScrap && i.getWeightKg() > minKg))
                .map(PurchaseOrder::getCustomer)
                .forEach(c -> matched.putIfAbsent(c.getCustomerId(), c));
        return new ArrayList<>(matched.values());
    }

    // 7. Khách thiếu địa chỉ hoặc số điện thoại.
    public List<Customer> findCustomersMissingAddressOrPhone() {
        return customers.stream()
                .filter(c -> c != null && (isBlank(c.getAddress()) || isBlank(c.getPhone())))
                .collect(Collectors.toList());
    }

    // 8. Số điện thoại bắt đầu bằng đầu số.
    public List<Customer> findByPhonePrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) return new ArrayList<>();
        String start = prefix.trim();
        return customers.stream()
                .filter(c -> c != null && c.getPhone() != null && c.getPhone().startsWith(start))
                .collect(Collectors.toList());
    }

    // 9. Khách hàng VIP.
    public List<Customer> getVipCustomers() {
        return customers.stream()
                .filter(c -> c != null && c.getCustomerType() == CustomerType.VIP)
                .collect(Collectors.toList());
    }

    // 10. Tổng khối lượng theo loại phế liệu.
    public Map<String, Double> totalWeightByScrapType(List<ScrapItem> scrapItems) {
        Map<String, Double> totals = new LinkedHashMap<>();
        if (scrapItems == null) return totals;
        scrapItems.stream()
                .filter(item -> item != null)
                .forEach(item -> totals.merge(getScrapCategory(item), item.getWeight(), Double::sum));
        return totals;
    }

    private String getScrapCategory(ScrapItem item) {
        if (item instanceof PlasticScrap) return "Nhựa";
        if (item instanceof PaperScrap) return "Giấy";
        if (item instanceof MetalScrap) return "Kim loại";
        if (item instanceof EWasteScrap) return "Điện tử";
        return "Khác";
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void printCustomers(String title, List<Customer> result) {
        System.out.println("\n--- " + title + " ---");
        if (result == null || result.isEmpty()) {
            System.out.println("Không tìm thấy khách hàng.");
            return;
        }
        result.stream().filter(c -> c != null).forEach(Customer::displayInfo);
    }
}
