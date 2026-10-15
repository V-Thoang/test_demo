package manager;

import enums.CustomerType;
import model.Customer;
import model.PlasticScrap;
import model.PaperScrap;
import model.MetalScrap;
import model.EWasteScrap;
import model.PurchaseOrder;
import model.PurchaseOrderItem;
import model.ScrapItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thực hiện 10 truy vấn khách hàng và phế liệu bằng kiến thức Java cơ bản:
 * vòng lặp for, câu lệnh if, ArrayList và Map.
 */
public class CustomerQueries {

    private final List<Customer> customers;
    private final List<PurchaseOrder> purchaseOrders;

    public CustomerQueries(List<Customer> customers, List<PurchaseOrder> purchaseOrders) {
        this.customers = new ArrayList<Customer>();
        this.purchaseOrders = new ArrayList<PurchaseOrder>();

        if (customers != null) {
            for (Customer customer : customers) {
                this.customers.add(customer);
            }
        }

        if (purchaseOrders != null) {
            for (PurchaseOrder order : purchaseOrders) {
                this.purchaseOrders.add(order);
            }
        }
    }

    // Câu 1: Tìm khách hàng theo mã khách hàng.
    public List<Customer> findByCustomerId(String customerId) {
        List<Customer> result = new ArrayList<Customer>();

        for (Customer customer : customers) {
            if (customer != null && customerId != null
                    && customer.getCustomerId().equalsIgnoreCase(customerId.trim())) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 2: Lọc khách hàng theo số điện thoại đã đăng ký.
    public List<Customer> findByPhone(String phone) {
        List<Customer> result = new ArrayList<Customer>();

        if (phone == null) {
            return result;
        }

        for (Customer customer : customers) {
            if (customer != null && customer.getPhone() != null
                    && customer.getPhone().equals(phone.trim())) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 3: Tìm khách hàng theo tên; cho phép nhập một phần tên.
    public List<Customer> findByName(String nameKeyword) {
        List<Customer> result = new ArrayList<Customer>();

        if (nameKeyword == null || nameKeyword.trim().isEmpty()) {
            return result;
        }

        String keyword = nameKeyword.trim().toLowerCase();

        for (Customer customer : customers) {
            if (customer != null && customer.getName() != null
                    && customer.getName().toLowerCase().contains(keyword)) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 4: Lấy danh sách tất cả khách hàng.
    public List<Customer> getAllCustomers() {
        List<Customer> result = new ArrayList<Customer>();

        for (Customer customer : customers) {
            result.add(customer);
        }

        return result;
    }

    // Câu 5: Lọc khách hàng theo loại khách hàng.
    public List<Customer> findByCustomerType(CustomerType customerType) {
        List<Customer> result = new ArrayList<Customer>();

        if (customerType == null) {
            return result;
        }

        for (Customer customer : customers) {
            if (customer != null && customer.getCustomerType() == customerType) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 6: Tìm khách hàng có ít nhất một mặt hàng phế liệu nhựa nặng hơn minKg.
    // Mỗi khách hàng chỉ xuất hiện một lần trong kết quả.
    public List<Customer> findCustomersSellingPlasticOver(double minKg) {
        List<Customer> result = new ArrayList<Customer>();

        for (PurchaseOrder order : purchaseOrders) {
            if (order == null || order.getCustomer() == null || order.getItems() == null) {
                continue;
            }

            Customer customer = order.getCustomer();
            boolean foundPlastic = false;

            for (PurchaseOrderItem orderItem : order.getItems()) {
                if (orderItem != null && orderItem.getItem() instanceof PlasticScrap
                        && orderItem.getWeightKg() > minKg) {
                    foundPlastic = true;
                    break;
                }
            }

            if (foundPlastic && !containsCustomer(result, customer.getCustomerId())) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 7: Tìm khách hàng thiếu địa chỉ hoặc số điện thoại.
    public List<Customer> findCustomersMissingAddressOrPhone() {
        List<Customer> result = new ArrayList<Customer>();

        for (Customer customer : customers) {
            if (customer != null
                    && (isBlank(customer.getAddress()) || isBlank(customer.getPhone()))) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 8: Tìm khách hàng có số điện thoại bắt đầu bằng đầu số được nhập.
    public List<Customer> findByPhonePrefix(String prefix) {
        List<Customer> result = new ArrayList<Customer>();

        if (prefix == null || prefix.trim().isEmpty()) {
            return result;
        }

        String phonePrefix = prefix.trim();

        for (Customer customer : customers) {
            if (customer != null && customer.getPhone() != null
                    && customer.getPhone().startsWith(phonePrefix)) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 9: Lấy danh sách khách hàng VIP.
    public List<Customer> getVipCustomers() {
        List<Customer> result = new ArrayList<Customer>();

        for (Customer customer : customers) {
            if (customer != null && customer.getCustomerType() == CustomerType.VIP) {
                result.add(customer);
            }
        }

        return result;
    }

    // Câu 10: Tính tổng khối lượng theo loại phế liệu từ danh sách đầu vào.
    public Map<String, Double> totalWeightByScrapType(List<ScrapItem> scrapItems) {
        Map<String, Double> totals = new LinkedHashMap<String, Double>();

        if (scrapItems == null) {
            return totals;
        }

        for (ScrapItem item : scrapItems) {
            if (item == null) {
                continue;
            }

            String category = getScrapCategory(item);
            double currentTotal = 0;

            if (totals.containsKey(category)) {
                currentTotal = totals.get(category);
            }

            totals.put(category, currentTotal + item.getWeight());
        }

        return totals;
    }

    // Xác định nhóm phế liệu dựa trên lớp của đối tượng.
    private String getScrapCategory(ScrapItem item) {
        if (item instanceof PlasticScrap) {
            return "Nhựa";
        } else if (item instanceof PaperScrap) {
            return "Giấy";
        } else if (item instanceof MetalScrap) {
            return "Kim loại";
        } else if (item instanceof EWasteScrap) {
            return "Điện tử";
        } else {
            return "Khác";
        }
    }

    // Kiểm tra khách hàng đã có trong danh sách kết quả chưa.
    private boolean containsCustomer(List<Customer> list, String customerId) {
        for (Customer customer : list) {
            if (customer != null && customer.getCustomerId().equals(customerId)) {
                return true;
            }
        }

        return false;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // In danh sách khách hàng ra màn hình.
    public static void printCustomers(String title, List<Customer> result) {
        System.out.println("\n--- " + title + " ---");

        if (result == null || result.isEmpty()) {
            System.out.println("Không tìm thấy khách hàng.");
            return;
        }

        for (Customer customer : result) {
            if (customer != null) {
                customer.displayInfo();
            }
        }
    }
}
