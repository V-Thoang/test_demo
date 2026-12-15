package mohinh;

import java.time.LocalDateTime;
import java.util.List;

/** Lượt giữ ghế tạm có hạn dùng; khi hết hạn ghế được trả lại sơ đồ. */
public class GiuGheTam {
    private final String maGiu;
    private final String maSuat;
    private final String tenKhach;
    private final String soDienThoai;
    private final List<String> danhSachGhe;
    private final LocalDateTime thoiGianBatDau;
    private final LocalDateTime hetHan;

    public GiuGheTam(String maGiu, String maSuat, String tenKhach, String soDienThoai,
                     List<String> danhSachGhe, LocalDateTime thoiGianBatDau, LocalDateTime hetHan) {
        this.maGiu = batBuoc(maGiu, "Mã giữ ghế").toUpperCase(java.util.Locale.ROOT);
        this.maSuat = batBuoc(maSuat, "Mã suất").toUpperCase(java.util.Locale.ROOT);
        this.tenKhach = batBuoc(tenKhach, "Tên khách hàng");
        this.soDienThoai = soDienThoai == null ? "" : soDienThoai.trim();
        if (danhSachGhe == null || danhSachGhe.isEmpty()) throw new IllegalArgumentException("Lượt giữ phải có ít nhất một ghế.");
        this.danhSachGhe = List.copyOf(danhSachGhe);
        this.thoiGianBatDau = java.util.Objects.requireNonNull(thoiGianBatDau, "Thời điểm giữ không được null.");
        this.hetHan = java.util.Objects.requireNonNull(hetHan, "Thời điểm hết hạn không được null.");
        if (!hetHan.isAfter(thoiGianBatDau)) throw new IllegalArgumentException("Thời điểm hết hạn phải sau thời điểm bắt đầu.");
    }

    private static String batBuoc(String giaTri, String truong) {
        if (giaTri == null || giaTri.isBlank()) throw new IllegalArgumentException(truong + " không được để trống.");
        return giaTri.trim();
    }

    public String getMaGiu() { return maGiu; }
    public String getMaSuat() { return maSuat; }
    public String getTenKhach() { return tenKhach; }
    public String getSoDienThoai() { return soDienThoai; }
    public List<String> getDanhSachGhe() { return danhSachGhe; }
    public LocalDateTime getThoiGianBatDau() { return thoiGianBatDau; }
    public LocalDateTime getHetHan() { return hetHan; }
    public boolean daHetHan(LocalDateTime hienTai) { return !hienTai.isBefore(hetHan); }

    @Override
    public String toString() {
        return maGiu + " | " + tenKhach + " | ghế " + String.join(", ", danhSachGhe)
                + " | hết hạn " + hetHan.toString().replace('T', ' ');
    }
}
