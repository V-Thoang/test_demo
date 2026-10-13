import enums.CustomerType;
import enums.MetalType;
import enums.OrderStatus;
import event.EventManager;
import event.EventListener;
import event.ShopEvent;
import manager.InventoryManager;
import model.Cart;
import model.Customer;
import model.Invoice;
import model.MetalScrap;
import model.PurchaseOrder;
import model.ScrapItem;
import payment.CashPayment;
import payment.Payment;
import reward.CustomerReward;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Kiểm thử khói không phụ thuộc JUnit.
 *
 * Chạy từ thư mục gốc:
 *   javac -d out $(find src tests -name "*.java")
 *   java -cp out BusinessRulesSmokeTest
 */
public final class BusinessRulesSmokeTest {
    private BusinessRulesSmokeTest() {}

    public static void main(String[] args) {
        testCartAndOrderSnapshot();
        testPaymentLifecycle();
        testCustomerAndRewardValidation();
        testInventoryDoesNotGoNegative();
        testEventSubscription();
        System.out.println("PASS: tất cả kiểm thử nghiệp vụ đều thành công.");
    }

    private static void testCartAndOrderSnapshot() {
        ScrapItem scrap = new MetalScrap("T-01", "Sắt thử nghiệm",
                10_000, 0.0, MetalType.KIM_LOAI_DEN);
        Cart cart = new Cart();
        cart.addItem(scrap, 2.5);
        assertEquals(25_000.0, cart.calTotal(), "Tổng tiền giỏ hàng");

        // Thay đổi dữ liệu danh mục không được sửa ngược số tiền đã chốt trong giỏ/phiếu.
        scrap.setPricePerKg(30_000);
        scrap.setWeight(99.0);
        assertEquals(25_000.0, cart.calTotal(), "Giỏ hàng phải giữ giá/khối lượng đã chụp");

        PurchaseOrder order = new PurchaseOrder("PO-TEST", "Khách thử", cart);
        scrap.setPricePerKg(50_000);
        scrap.setWeight(120.0);
        assertEquals(25_000.0, order.calTotal(), "Phiếu thu mua phải giữ giá/khối lượng đã chốt");
    }

    private static void testPaymentLifecycle() {
        Cart cart = new Cart();
        cart.addItem(new MetalScrap("T-02", "Nhôm thử nghiệm",
                20_000, 0.0, MetalType.KIM_LOAI_MAU), 2.0);
        PurchaseOrder order = new PurchaseOrder("PO-PAY", "Khách thử", cart);
        Payment payment = new CashPayment("Khách thử", "TX-TEST");
        Invoice invoice = new Invoice("INV-TEST", order, payment);

        invoice.processPayment();
        assertEquals(OrderStatus.COMPLETED, order.getStatus(), "Trạng thái sau thanh toán");
        expectThrows(IllegalStateException.class, invoice::processPayment,
                "Không cho phép thanh toán phiếu hai lần");
        expectThrows(IllegalArgumentException.class, () -> payment.pay(-1),
                "Không chấp nhận số tiền âm");
    }

    private static void testCustomerAndRewardValidation() {
        Customer customer = new Customer("C-TEST", "Khách thử", "", "", CustomerType.VIP);
        customer.addRewardPoints(10);
        assertEquals(10, customer.getRewardPoints(), "Điểm thưởng");
        assertEquals(CustomerType.VIP, customer.getCustomerType(), "Loại khách hàng");
        expectThrows(IllegalArgumentException.class, () -> customer.addRewardPoints(-1),
                "Không chấp nhận điểm thưởng âm");
        expectThrows(IllegalArgumentException.class, () -> new CustomerReward(1.5),
                "Tỷ lệ thưởng không được vượt quá 100%");
    }

    private static void testInventoryDoesNotGoNegative() {
        InventoryManager inventory = new InventoryManager("T-03", 5.0, 10.0);
        expectThrows(IllegalArgumentException.class, () -> inventory.removeStock(6.0),
                "Không cho xuất vượt tồn kho");
        assertEquals(5.0, inventory.checkStock(), "Tồn kho không đổi khi xuất thất bại");
        inventory.addStock(2.0);
        assertEquals(7.0, inventory.checkStock(), "Tồn kho sau khi nhập");
    }

    private static void testEventSubscription() {
        EventManager manager = new EventManager();
        AtomicInteger received = new AtomicInteger();
        EventListener listener = event -> received.incrementAndGet();

        manager.subscribe(listener);
        manager.publish(new ShopEvent("TEST_EVENT", "Thông báo thử"));
        assertEquals(1, received.get(), "Listener phải nhận sự kiện");
        manager.unsubscribe(listener);
        manager.publish(new ShopEvent("TEST_EVENT", "Thông báo sau hủy đăng ký"));
        assertEquals(1, received.get(), "Listener đã hủy đăng ký không nhận sự kiện");
    }

    private static void assertEquals(double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 0.000001) {
            throw new AssertionError(label + ": mong đợi " + expected + ", thực tế " + actual);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + ": mong đợi " + expected + ", thực tế " + actual);
        }
    }

    private static void expectThrows(Class<? extends Throwable> expectedType,
                                     Runnable action, String label) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return;
            }
            throw new AssertionError(label + ": loại lỗi không đúng, nhận được "
                    + actual.getClass().getSimpleName(), actual);
        }
        throw new AssertionError(label + ": lẽ ra phải phát sinh "
                + expectedType.getSimpleName());
    }
}
