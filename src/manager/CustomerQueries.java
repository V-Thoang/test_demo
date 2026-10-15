package manager;

import enums.CustomerType;
import model.Customer;
import model.PlasticScrap;
import model.PurchaseOrder;
import model.PurchaseOrderItem;
import model.ScrapItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Các truy vấn khách hàng và tổng hợp phế liệu sử dụng Stream/Lambda.
 *
 * Dữ liệu khách hàng và phiếu thu mua được truyền từ chương trình chính vào đây.
 * Câu 6 dùng PurchaseOrder để xác định chính xác khách hàng bán phế liệu nhựa
 * trên 3 kg, vì PurchaseOrder đã liên kết khách hàng với các mặt hàng giao dịch.
 */
public class CustomerQueries {

    private final List<Customer> customers;
    private final List<PurchaseOrder> purchaseOrders;

    public CustomerQueries(List<Customer> customers, List<PurchaseOrder> purchaseOrders) {
        this.customers = customers == null ? new ArrayList<>() : new ArrayList<>(customers);
        this.purchaseOrders = purchaseOrders == null ? new ArrayList<>() : new ArrayList<>(purchaseOrders);
    }

    // 1. Tìm khách hàng theo mã khách hàng.
    public List<Customer> findByCustomerId(String customerId) {
        return customers.stream()
                .filter(c -> c.getCustomerId().equalsIgnoreCase(safe(customerId)))
                .collect(Collectors.toList());
    }

    // 2. Lọc khách hàng theo số điện thoại đăng ký.
    public List<Customer> findByPhone(String phone) {
        String keyword = safe(phone);
        return customers.stream()
                .filter(c -> safe(c.getPhone()).equals(keyword))
                .collect(Collectors.toList());
    }

    // 3. Tìm khách hàng theo tên, hỗ trợ tìm gần đúng/chứa ký tự.
    public List<Customer> findByName(String nameKeyword) {
        String keyword = safe(nameKeyword).toLowerCase(Locale.ROOT);
        if (keyword.isEmpty()) {
            return new ArrayList<>();
        }
        return customers.stream()
                .filter(c -> c.getName().toLowerCase(Locale.ROOT).contains(keyword))
                .collect(Collectors.toList());
    }

    // 4. Lấy toàn bộ khách hàng.
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    // 5. Lọc khách hàng theo loại khách hàng (REGULAR, VIP, AGENCY).
    public List<Customer> findByCustomerType(CustomerType customerType) {
        if (customerType == null) {
            return new ArrayList<>();
        }
        return customers.stream()
                .filter(c -> c.getCustomerType() == customerType)
                .collect(Collectors.toList());
    }

    // 6. Khách hàng bán phế liệu nhựa trên 3 kg trong ít nhất một phiếu thu mua.
    // Nếu cùng một khách xuất hiện ở nhiều phiếu, chỉ trả về một lần theo mã khách hàng.
    public List<Customer> findCustomersSellingPlasticOver(double minKg) {
        Map<String, Customer> matched = new LinkedHashMap<>();

        for (PurchaseOrder purchaseOrder : purchaseOrders) {
            if (purchaseOrder == null || purchaseOrder.getCustomer() == null) {
                continue;
            }

            boolean hasPlasticOverLimit = purchaseOrder.getItems().stream()
                    .filter(item -> item.getItem() instanceof PlasticScrap)
                    .anyMatch(item -> item.getWeightKg() > minKg);

            if (hasPlasticOverLimit) {
                Customer customer = purchaseOrder.getCustomer();
                matched.putIfAbsent(customer.getCustomerId(), customer);
            }
        }

        return new ArrayList<>(matched.values());
    }

    // 7. Khách chưa cung cấp địa chỉ hoặc số điện thoại.
    // Constructor Customer hiện tại đang chặn dữ liệu null/rỗng,
    // nhưng truy vấn này vẫn hữu ích khi dữ liệu được nhập/import từ nguồn khác.
    public List<Customer> findCustomersMissingAddressOrPhone() {
        return customers.stream()
                .filter(c -> isBlank(c.getAddress()) || isBlank(c.getPhone()))
                .collect(Collectors.toList());
    }

    // 8. Lọc số điện thoại bắt đầu bằng đầu số cho trước.
    public List<Customer> findByPhonePrefix(String prefix) {
        String keyword = safe(prefix);
        if (keyword.isEmpty()) {
            return new ArrayList<>();
        }
        return customers.stream()
                .filter(c -> safe(c.getPhone()).startsWith(keyword))
                .collect(Collectors.toList());
    }

    // 9. Lấy các khách hàng VIP.
    public List<Customer> getVipCustomers() {
        return findByCustomerType(CustomerType.VIP);
    }

    // 10. Tính tổng khối lượng theo loại phế liệu (nhựa, giấy, kim loại, điện tử)
    // trên danh sách mặt hàng đầu vào. Nếu cùng một mặt hàng xuất hiện ở nhiều
    // phiếu, tổng này cộng theo từng dòng giao dịch.
    public Map<String, Double> totalWeightByScrapType(List<ScrapItem> scrapItems) {
        if (scrapItems == null) {
            return new LinkedHashMap<>();
        }

        Map<String, Double> totals = new LinkedHashMap<>();
        for (ScrapItem item : scrapItems) {
            if (item == null) {
                continue;
            }
            String category = getScrapCategory(item);
            totals.merge(category, item.getWeight(), Double::sum);
        }
        return totals;
    }

    private String getScrapCategory(ScrapItem item) {
        if (item instanceof PlasticScrap) return "Nhựa";
        if (item instanceof model.PaperScrap) return "Giấy";
        if (item instanceof model.MetalScrap) return "Kim loại";
        if (item instanceof model.EWasteScrap) return "Điện tử";
        return "Khác";
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // In kết quả để dùng nhanh trong Main.
    public static void printCustomers(String title, List<Customer> result) {
        System.out.println("\n--- " + title + " ---");
        if (result == null || result.isEmpty()) {
            System.out.println("Không tìm thấy khách hàng.");
            return;
        }
        result.forEach(Customer::displayInfo);
    }
}
