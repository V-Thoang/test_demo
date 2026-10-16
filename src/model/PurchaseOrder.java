package model;
import enums.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp đại diện cho Phiếu thu mua phế liệu chính thức.
 * Lưu trữ thông tin toàn bộ giao dịch: khách hàng bán, danh sách chi tiết hàng (PurchaseOrderItem),
 * tổng tiền phải thanh toán, trạng thái phiếu (OrderStatus) và thời gian lập phiếu.
 */
public class PurchaseOrder {
    private String orderId;
    private Customer customer;
    private List<PurchaseOrderItem> order = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;
    private Invoice invoice;

    public void addItem(ScrapItem item) {
        order.add(new PurchaseOrderItem(item));
    }

    public void removeItem(String id) {
        order.removeIf(orderItem -> orderItem.getItem().getId().equals(id));
    }

    // Constructor cũ: tạo mã chi tiết dễ đọc dựa trên mã đơn hàng.
    public PurchaseOrder(String orderId, Customer customer, Cart cart) {
        this(orderId, customer, cart, taoDanhSachMaChiTiet(orderId, cart));
    }

    // Constructor cho phép nhập mã từng dòng chi tiết đơn hàng từ Main.
    public PurchaseOrder(String orderId, Customer customer, Cart cart, List<String> purchaseOrderItemIds) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống!");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Khách hàng không được để trống!");
        }
        if (cart != null && cart.getCart() != null
                && (purchaseOrderItemIds == null || purchaseOrderItemIds.size() != cart.getCart().size())) {
            throw new IllegalArgumentException("Số mã chi tiết đơn hàng phải bằng số mặt hàng trong giỏ!");
        }

        this.orderId = orderId;
        this.customer = customer;
        this.status = OrderStatus.PROCESSING;

        if (cart != null && cart.getCart() != null) {
            for (int i = 0; i < cart.getCart().size(); i++) {
                CartItem x = cart.getCart().get(i);
                this.order.add(new PurchaseOrderItem(
                        purchaseOrderItemIds.get(i), x.getItem(), x.getPricePerKgNow(), x.getItem().getWeight()));
            }
        }
    }

    private static List<String> taoDanhSachMaChiTiet(String orderId, Cart cart) {
        List<String> ids = new ArrayList<>();
        if (cart != null && cart.getCart() != null) {
            for (int i = 0; i < cart.getCart().size(); i++) {
                ids.add(orderId + "_ITEM_" + (i + 1));
            }
        }
        return ids;
    }

    public double calTotal() {
        double tong = 0;
        for (PurchaseOrderItem x : order) {
            tong += x.calPrice();
        }
        return tong;
    }

    public double getTotalWeight() {
        double totalWeight = 0;
        for (PurchaseOrderItem x : order) {
            totalWeight += x.getWeightKg();
        }
        return totalWeight;
    }

    public void setStatus(OrderStatus status) { this.status = status; }
    public Customer getCustomer() { return this.customer; }
    public String getOrderId() { return this.orderId; }
    public List<PurchaseOrderItem> getItems() { return this.order; }
    public OrderStatus getStatus() { return this.status; }

    public Invoice getInvoice() { return this.invoice; }

    public void attachInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Hóa đơn không được để trống!");
        }
        if (this.invoice != null && this.invoice != invoice) {
            throw new IllegalStateException("Đơn hàng " + orderId + " đã có hóa đơn!");
        }
        this.invoice = invoice;
    }

    public void detachInvoice(Invoice invoice) {
        if (this.invoice == invoice) {
            this.invoice = null;
        }
    }

    public void showOrder() {
        System.out.println("====== Hóa đơn của bạn là ======");
        if (order.isEmpty()) {
            System.out.println("Hóa đơn không có gì");
        } else {
            System.out.println("Mã ID: " + orderId);
            System.out.println("Tên khách hàng : " + (customer != null ? customer.getName() : "Khách vãng lai"));
            System.out.println("Trạng thái : " + status);
            for (PurchaseOrderItem x : order) {
                System.out.println(x.getItem().getName() + " " + x.getItem().getWeight() + " kg | Thành tiền: " + x.calPrice() + " VNĐ");
            }
            System.out.println("------------------------------------------------------------------");
            System.out.println("TỔNG TIỀN: " + calTotal() + " VNĐ");
        }
    }
}
