package model;

import enums.OrderStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Phiếu thu mua chính thức.
 * Giữ constructor cũ nhận tên khách để tương thích với Main hiện tại; có thêm constructor
 * nhận Customer để các luồng có hồ sơ khách dùng được đối tượng khách hàng thay vì chỉ tên.
 */
public class PurchaseOrder {
    private final String orderId;
    private final Customer customer;
    private final String guestCustomerName;
    private final List<PurchaseOrderItem> order = new ArrayList<>();
    private OrderStatus status = OrderStatus.PROCESSING;

    /** Constructor tương thích với code cũ: tên khách được ghi nhận dạng khách vãng lai. */
    public PurchaseOrder(String orderId, String customerName, Cart cart) {
        this(orderId, null, normalizeGuestName(customerName), cart);
    }

    /** Tạo phiếu cho khách có hồ sơ mà không làm mơ hồ constructor cũ khi customerName là null. */
    public static PurchaseOrder forCustomer(String orderId, Customer customer, Cart cart) {
        return new PurchaseOrder(orderId, requireCustomer(customer), null, cart);
    }

    private PurchaseOrder(String orderId, Customer customer, String guestCustomerName, Cart cart) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã phiếu thu mua không được để trống.");
        }
        if (cart == null) {
            throw new IllegalArgumentException("Giỏ hàng không được null.");
        }
        this.orderId = orderId.trim();
        this.customer = customer;
        this.guestCustomerName = guestCustomerName;
        for (CartItem line : cart.getCart()) {
            addItem(line);
        }
    }

    private static Customer requireCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer không được null.");
        }
        return customer;
    }

    private static String normalizeGuestName(String customerName) {
        return customerName == null || customerName.trim().isEmpty()
                ? "Khách vãng lai" : customerName.trim();
    }

    private void ensureEditable() {
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Không thể sửa phiếu đã hoàn tất hoặc đã hủy.");
        }
    }

    /** Thêm theo giá và khối lượng hiện tại của ScrapItem (tương thích với code cũ). */
    public void addItem(ScrapItem item) {
        ensureEditable();
        order.add(new PurchaseOrderItem(item));
    }

    /** Sao chép đúng giá và khối lượng đã được chốt trong CartItem. */
    public void addItem(CartItem item) {
        ensureEditable();
        if (item == null) {
            throw new IllegalArgumentException("Dòng giỏ hàng không được null.");
        }
        order.add(new PurchaseOrderItem(
                item.getItem(), item.getPricePerKgNow(), item.getWeightKg()));
    }

    public void removeItem(String id) {
        ensureEditable();
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã mặt hàng cần xóa không được để trống.");
        }
        order.removeIf(line -> line.getItem().getId().equals(id));
    }

    public double calTotal() {
        double total = 0;
        for (PurchaseOrderItem line : order) {
            total += line.calPrice();
        }
        return total;
    }

    public String getOrderId() { return orderId; }

    /** Trả về tên khách để giữ tương thích với Invoice và Main hiện tại. */
    public String getCustomer() { return getCustomerName(); }

    public String getCustomerName() {
        if (customer != null) {
            return customer.getName();
        }
        return guestCustomerName == null ? "Khách vãng lai" : guestCustomerName;
    }

    public Customer getCustomerEntity() { return customer; }
    public OrderStatus getStatus() { return status; }

    /** Danh sách trả về chỉ đọc, tránh sửa phiếu mà bỏ qua kiểm soát trạng thái. */
    public List<PurchaseOrderItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(order));
    }

    public void complete() {
        if (status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Phiếu này đã được hoàn tất trước đó.");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Không thể hoàn tất phiếu đã hủy.");
        }
        if (order.isEmpty()) {
            throw new IllegalStateException("Không thể hoàn tất phiếu không có mặt hàng.");
        }
        status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Không thể hủy phiếu đã hoàn tất thanh toán.");
        }
        status = OrderStatus.CANCELLED;
    }

    public void showOrder() {
        System.out.println("====== PHIẾU THU MUA ======");
        System.out.println("Mã phiếu: " + orderId);
        System.out.println("Tên khách hàng: " + getCustomerName());
        System.out.println("Trạng thái: " + status);
        if (order.isEmpty()) {
            System.out.println("Phiếu chưa có mặt hàng.");
            return;
        }
        for (PurchaseOrderItem line : order) {
            System.out.println(line.getItem().getName()
                    + " | " + line.getWeightKg() + " kg"
                    + " x " + line.getPricePerKgNow() + " VNĐ/kg"
                    + " = " + line.calPrice() + " VNĐ");
        }
        System.out.println("------------------------------------------------------------------");
        System.out.println("TỔNG TIỀN: " + calTotal() + " VNĐ");
    }
}
