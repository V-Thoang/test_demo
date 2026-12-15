package mohinh;

import java.time.LocalDateTime;
import java.util.List;

public class Ve {
    private final String maVe;
    private final String maSuat;
    private final String tenKhach;
    private final String soDienThoai;
    private final List<String> danhSachGhe;
    private final LocalDateTime thoiGianDat;
    private TrangThaiVe trangThai;

    public Ve(String maVe, String maSuat, String tenKhach, String soDienThoai,
              List<String> danhSachGhe, LocalDateTime thoiGianDat) {
        this.maVe = batBuoc(maVe, "Mã vé").toUpperCase(java.util.Locale.ROOT);
        this.maSuat = batBuoc(maSuat, "Mã suất").toUpperCase(java.util.Locale.ROOT);
        this.tenKhach = batBuoc(tenKhach, "Tên khách hàng");
        this.soDienThoai = soDienThoai == null ? "" : soDienThoai.trim();
        if (danhSachGhe == null || danhSachGhe.isEmpty()) throw new IllegalArgumentException("Vé phải có ít nhất một ghế.");
        this.danhSachGhe = List.copyOf(danhSachGhe);
        this.thoiGianDat = java.util.Objects.requireNonNull(thoiGianDat, "Thời gian đặt không được null.");
        this.trangThai = TrangThaiVe.DA_XAC_NHAN;
    }

    private static String batBuoc(String giaTri, String truong) {
        if (giaTri == null || giaTri.isBlank()) throw new IllegalArgumentException(truong + " không được để trống.");
        return giaTri.trim();
    }

    public String getMaVe() { return maVe; }
    public String getMaSuat() { return maSuat; }
    public String getTenKhach() { return tenKhach; }
    public String getSoDienThoai() { return soDienThoai; }
    public List<String> getDanhSachGhe() { return danhSachGhe; }
    public LocalDateTime getThoiGianDat() { return thoiGianDat; }
    public TrangThaiVe getTrangThai() { return trangThai; }
    public int getSoLuongGhe() { return danhSachGhe.size(); }

    public void huy() { trangThai = TrangThaiVe.DA_HUY; }

    @Override
    public String toString() {
        return "Mã vé: " + maVe + ", suất: " + maSuat + ", khách: " + tenKhach
                + ", ghế: " + String.join(", ", danhSachGhe)
                + ", đặt lúc: " + thoiGianDat.toString().replace('T', ' ');
    }
}
