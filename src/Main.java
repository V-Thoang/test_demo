import enums.*;
import event.*;
import manager.*;
import model.*;
import payment.*;
import reward.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        // ==========================================
        // PHẦN 1: KIỂM THỬ TÍNH NĂNG LỌC PHẾ LIỆU (LAMBDA & STREAM)
        // ==========================================
        System.out.println("========== KIỂM THỬ LỌC PHẾ LIỆU ==========");

        List<ScrapItem> items = new ArrayList<>();
        items.add(new MetalScrap("M01", "Sắt vụn", 4000, 15.5, MetalType.KIM_LOAI_DEN));
        items.add(new MetalScrap("M02", "Nhôm khối", 15000, 0, MetalType.KIM_LOAI_MAU));
        items.add(new MetalScrap("M03", "Vỏ lon nhôm", 12000, 5.0, MetalType.KIM_LOAI_MAU));
        items.add(new PaperScrap("P01", "Giấy báo", 3000, 20.0, PaperType.NEWSPAPER));

        ScrapFilter filter = new ScrapFilter();

        System.out.println("--- 1. Lọc phế liệu có giá > 5000 ---");
        List<ScrapItem> highPriceScraps = filter.filter(items, i -> i.getPricePerKg() > 5000);
        highPriceScraps.forEach(System.out::println);

        System.out.println("\n--- 2. Lọc phế liệu có khối lượng > 0 (Còn hàng) ---");
        List<ScrapItem> availableScraps = filter.filter(items, i -> i.getWeight() > 0);
        availableScraps.forEach(System.out::println);

        System.out.println("\n--- 3. Lọc phế liệu có tên chứa chữ 'nhôm' ---");
        List<ScrapItem> nhomScraps = filter.filter(items, i -> i.getName().toLowerCase().contains("nhôm"));
        nhomScraps.forEach(System.out::println);


        // ==========================================
        // PHẦN 2: KIỂM THỬ TÍNH NĂNG THANH TOÁN (POLYMORPHISM)
        // ==========================================
        System.out.println("\n========== KIỂM THỬ THANH TOÁN ==========");
        CustomerReward Reward= new CustomerReward(0.02);
        Employee nv1= new Employee("id111","nguyen hoang luan", "0325728429", List.of("xom 1","van tuong"));
        Payment p1 = new CashPayment("8972964179","Nguyen Hoang Luan");
        Payment p2 = new BankPayment("9872461857","Vietcombank", "1012345678", "NGUYEN VAN A");
        Payment p3 = new EWalletPayment("9872461857","MoMo", "0909123456","nguyen the khang");

        p1.pay(300000);
        p2.pay(300000);
        p3.pay(300000);


        // ==========================================
        // PHẦN 3: KIỂM THỬ HỆ THỐNG SỰ KIỆN (EVENT)
        // ==========================================
        System.out.println("\n========== HỆ THỐNG SỰ KIỆN CỬA HÀNG ==========");

        EventManager eventManager = new EventManager();

        eventManager.subscribe(
                event -> System.out.println("[THÔNG BÁO] " + event.getMessage())
        );

        System.out.println("--- Giao dịch thu mua bắt đầu ---");

        eventManager.publish(
                new ShopEvent("ORDER_CREATED", "Phiếu thu mua PL001 đã được tạo!")
        );

        eventManager.publish(
                new ShopEvent("PAYMENT_SUCCESS", "Đã thanh toán 350.000 VND cho khách.")
        );


        // ==========================================
        // PHẦN 4: KIỂM THỬ QUẢN LÝ TỒN KHO (PHẦN F - INVENTORY MANAGER)
        // ==========================================
        System.out.println("\n========== KIỂM THỬ TỒN KHO PHẾ LIỆU ==========");

        // Khởi tạo quản lý kho cho mặt hàng "M01" với số lượng tồn 50kg, sức chứa tối đa 100kg
        InventoryManager inventoryM01 = new InventoryManager("M01", 50.0, 100.0);

        System.out.println("Tồn kho hiện tại M01: " + inventoryM01.checkStock() + " kg");

        // Nhập thêm 20kg vào kho
        inventoryM01.addStock(20.0, eventManager);
        System.out.println("Tồn kho sau khi nhập: " + inventoryM01.checkStock() + " kg");

        // Nhập vượt sức chứa để kiểm tra cảnh báo event (70 + 40 = 110kg > 100kg)
        inventoryM01.addStock(40.0, eventManager);

        // Xuất kho 30kg
        inventoryM01.removeStock(30.0);
        System.out.println("Tồn kho sau khi xuất tái chế: " + inventoryM01.checkStock() + " kg");


        // ==========================================
        // PHẦN 5: KIỂM THỬ CHÍNH SÁCH THƯỞNG (PHẦN G - REWARDABLE)
        // ==========================================
        System.out.println("\n========== KIỂM THỬ THƯỞNG & CHIẾT KHẤU ==========");

        // Cách 1: Sử dụng class CustomerReward (Tỷ lệ thưởng 5%)
        Rewardable rewardPolicy = new CustomerReward(0.05);
        double bonusMoney = rewardPolicy.calculateReward(50.0, 350000.0);
        System.out.println("Tiền thưởng cho khách (5%): " + bonusMoney + " VNĐ");

        // Cách 2: Sử dụng biểu thức Lambda trực tiếp (Thưởng 1.000 VNĐ cho mỗi kg nếu bán trên 20kg)
        Rewardable bulkReward = (weight, basePrice) -> (weight >= 20.0) ? weight * 1000 : 0;
        System.out.println("Tiền thưởng lô hàng lớn (>20kg): " + bulkReward.calculateReward(25.0, 350000.0) + " VNĐ");


        // ==========================================
        // PHẦN 6: KIỂM THỬ DẠNG GENERIC (PHẦN H - MANAGER<T>)
        // ==========================================
        System.out.println("\n========== KIỂM THỬ GENERIC MANAGER<T> ==========");

        Manager<ScrapItem> scrapManager = new Manager<>();
        scrapManager.add(new PlasticScrap("PL01", "Chai nhựa PET", 8000, 12.0, PlasticType.PET));
        scrapManager.add(new EWasteScrap("E01", "Bo mạch cũ", 50000, 2.5, EWasteType.CLEANORIGIN));

        System.out.println("Tổng số mặt hàng trong ScrapManager: " + scrapManager.size());

        // Tìm kiếm các mặt hàng có giá lớn hơn 10.000 VNĐ dùng Predicate & Stream
        List<ScrapItem> expensiveItems = scrapManager.find(item -> item.getPricePerKg() > 10000);
        System.out.println("Các mặt hàng giá > 10.000 VNĐ:");
        expensiveItems.forEach(System.out::println);


        // ==========================================
        // PHẦN 7: KIỂM THỬ HÓA ĐƠN (PHẦN K - INVOICE)
        // ==========================================
        System.out.println("\n========== KIỂM THỬ HÓA ĐƠN (INVOICE) ==========");

        ScrapItem sat = new MetalScrap("M01", "Sắt vụn", 10000, 25.0, MetalType.KIM_LOAI_DEN);
        ScrapItem nhom = new MetalScrap("M02", "Nhôm", 20000, 5.0, MetalType.KIM_LOAI_MAU);

        Cart cart = new Cart("CART001");
        cart.addItem(sat);
        cart.addItem(nhom);
        Customer khachhang1=new Customer("id001","nguyen van thoang","0384726422","hcm", CustomerType.VIP);
        PurchaseOrder order = new PurchaseOrder("PL001", khachhang1, cart);
        Payment paymentMethod = new CashPayment("8320487362","nguyen van thoang");

        Invoice invoice = new Invoice("INV-999", order, paymentMethod,nv1,Reward);
        invoice.printInvoice();

        // ==========================================
        // PHẦN 8: KIỂM THỬ 10 TRUY VẤN KHÁCH HÀNG
        // ==========================================
        System.out.println("\n========== KIỂM THỬ 10 TRUY VẤN KHÁCH HÀNG ==========");

        List<Customer> customersForQuery = new ArrayList<>();
        Customer kh1 = new Customer("KH001", "Nguyen Van An", "0901234567", "TP.HCM", CustomerType.VIP);
        Customer kh2 = new Customer("KH002", "Tran Thi Binh", "0912345678", "Binh Duong", CustomerType.REGULAR);
        Customer kh3 = new Customer("KH003", "Le Van Cuong", "0987654321", "Dong Nai", CustomerType.AGENCY);

        customersForQuery.add(kh1);
        customersForQuery.add(kh2);
        customersForQuery.add(kh3);

        // Tạo dữ liệu phế liệu để kiểm tra truy vấn.
        ScrapItem nhuaQuery1 = new PlasticScrap("QPL01", "Chai nhựa PET", 8000, 5.0, PlasticType.PET);
        ScrapItem giayQuery = new PaperScrap("QPA01", "Giấy carton", 3000, 2.0, PaperType.NEWSPAPER);
        ScrapItem nhuaQuery2 = new PlasticScrap("QPL02", "Nhựa HDPE", 6000, 1.5, PlasticType.HDPE);
        ScrapItem kimLoaiQuery = new MetalScrap("QME01", "Sắt vụn", 7000, 4.0, MetalType.KIM_LOAI_DEN);
        ScrapItem dienTuQuery = new EWasteScrap("QEW01", "Bo mạch cũ", 15000, 0.8, EWasteType.CLEANORIGIN);

        List<ScrapItem> scrapItemsForQuery = Arrays.asList(
                nhuaQuery1, giayQuery, nhuaQuery2, kimLoaiQuery, dienTuQuery);

        // Tạo phiếu thu mua gắn với khách hàng để kiểm thử câu 6.
        Cart cartQuery1 = new Cart("Q-CART01");
        cartQuery1.addItem(nhuaQuery1);
        cartQuery1.addItem(giayQuery);
        PurchaseOrder orderQuery1 = new PurchaseOrder("Q-PO01", kh1, cartQuery1);

        Cart cartQuery2 = new Cart("Q-CART02");
        cartQuery2.addItem(nhuaQuery2);
        cartQuery2.addItem(kimLoaiQuery);
        PurchaseOrder orderQuery2 = new PurchaseOrder("Q-PO02", kh2, cartQuery2);

        List<PurchaseOrder> ordersForQuery = Arrays.asList(orderQuery1, orderQuery2);
        CustomerQueries customerQueries = new CustomerQueries(customersForQuery, ordersForQuery);

        // Câu 1: Tìm theo mã khách hàng.
        CustomerQueries.printCustomers("Câu 1 - Tìm mã KH001",
                customerQueries.findByCustomerId("KH001"));

        // Câu 2: Tìm theo số điện thoại.
        CustomerQueries.printCustomers("Câu 2 - Tìm số điện thoại 0912345678",
                customerQueries.findByPhone("0912345678"));

        // Câu 3: Tìm tên chứa từ khóa (không phân biệt chữ hoa/thường).
        CustomerQueries.printCustomers("Câu 3 - Tìm tên chứa 'van'",
                customerQueries.findByName("van"));

        // Câu 4: Lấy tất cả khách hàng.
        CustomerQueries.printCustomers("Câu 4 - Tất cả khách hàng",
                customerQueries.getAllCustomers());

        // Câu 5: Lọc theo loại khách hàng.
        CustomerQueries.printCustomers("Câu 5 - Khách hàng REGULAR",
                customerQueries.findByCustomerType(CustomerType.REGULAR));

        // Câu 6: Khách hàng có phế liệu nhựa trên 3 kg.
        CustomerQueries.printCustomers("Câu 6 - Khách bán nhựa trên 3 kg",
                customerQueries.findCustomersSellingPlasticOver(3.0));

        // Câu 7: Khách thiếu địa chỉ hoặc số điện thoại.
        CustomerQueries.printCustomers("Câu 7 - Khách thiếu địa chỉ hoặc số điện thoại",
                customerQueries.findCustomersMissingAddressOrPhone());

        // Câu 8: Lọc theo đầu số điện thoại.
        CustomerQueries.printCustomers("Câu 8 - Số điện thoại bắt đầu bằng 090",
                customerQueries.findByPhonePrefix("090"));

        // Câu 9: Lấy khách hàng VIP.
        CustomerQueries.printCustomers("Câu 9 - Khách hàng VIP",
                customerQueries.getVipCustomers());

        // Câu 10: Tính tổng khối lượng theo nhóm phế liệu.
        System.out.println("\n--- Câu 10 - Tổng khối lượng theo loại phế liệu ---");
        Map<String, Double> weightByType = customerQueries.totalWeightByScrapType(scrapItemsForQuery);
        weightByType.forEach((type, weight) ->
                System.out.println(type + ": " + weight + " kg"));

    }
}