package payment;

import model.Employee;

/** Mô phỏng chi trả tiền mặt cho khách bán phế liệu. */
public class CashPayment implements Payment {
    private final String payId;
    private final Employee employee;
    private final String tenKhachHang;

    public CashPayment(String tenKhachHang, String payId, Employee employee) {
        if (tenKhachHang == null || tenKhachHang.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống.");
        }
        if (payId == null || payId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã giao dịch không được để trống.");
        }
        this.payId = payId.trim();
        this.employee = employee;
        this.tenKhachHang = tenKhachHang.trim();
    }

    public CashPayment(String tenKhachHang, String payId) {
        this(tenKhachHang, payId, null);
    }

    @Override
    public void pay(double soTien) {
        Payment.validateAmount(soTien);
        System.out.println("[Thanh toán tiền mặt] " + soTien
                + " VNĐ cho khách hàng: " + tenKhachHang
                + " | Mã giao dịch: " + payId);
    }

    @Override
    public String getPayment() {
        String employeeInfo = employee == null ? "" : "\n" + employee.getThongTin();
        return "Tên khách hàng: " + tenKhachHang
                + " | Mã giao dịch: " + payId + employeeInfo;
    }
}
