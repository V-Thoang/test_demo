package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Thông tin nhân viên được dùng trong nội dung phương thức thanh toán. */
public class Employee {
    private final String tenNhanVien;
    private final String sdt;
    private final List<String> diaChi;

    public Employee(String tenNhanVien, String sdt, List<String> diaChi) {
        if (tenNhanVien == null || tenNhanVien.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhân viên không được để trống.");
        }
        this.tenNhanVien = tenNhanVien.trim();
        this.sdt = sdt == null ? "" : sdt.trim();

        List<String> addressCopy = new ArrayList<>();
        if (diaChi != null) {
            for (String address : diaChi) {
                if (address != null && !address.trim().isEmpty()) {
                    addressCopy.add(address.trim());
                }
            }
        }
        this.diaChi = addressCopy;
    }

    public String getThongTin() {
        StringBuilder result = new StringBuilder("Tên nhân viên: ")
                .append(tenNhanVien)
                .append(" | Số điện thoại: ")
                .append(sdt)
                .append(" | Địa chỉ: ");
        result.append(diaChi.isEmpty() ? "Chưa cập nhật" : String.join("; ", diaChi));
        return result.toString();
    }

    /** Trả về danh sách chỉ đọc để bên ngoài không sửa được dữ liệu bên trong. */
    public List<String> getDiaChi() {
        return Collections.unmodifiableList(new ArrayList<>(diaChi));
    }

    public String getTenNhanVien() { return tenNhanVien; }
    public String getSdt() { return sdt; }
}
