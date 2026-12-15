package mohinh;

import java.time.LocalDateTime;

public class LuotCho {
    private final String maYeuCau;
    private final String maSuat;
    private final String tenKhach;
    private final String soDienThoai;
    private final int soGhe;
    private final LocalDateTime thoiGianDangKy;

    public LuotCho(String maYeuCau, String maSuat, String tenKhach, String soDienThoai,
                   int soGhe, LocalDateTime thoiGianDangKy) {
        this.maYeuCau = batBuoc(maYeuCau, "Mã yêu cầu").toUpperCase(java.util.Locale.ROOT);
        this.maSuat = batBuoc(maSuat, "Mã suất").toUpperCase(java.util.Locale.ROOT);
        this.tenKhach = batBuoc(tenKhach, "Tên khách hàng");
        this.soDienThoai = soDienThoai == null ? "" : soDienThoai.trim();
        if (soGhe < 1) throw new IllegalArgumentException("Số ghế chờ phải lớn hơn 0.");
        this.soGhe = soGhe;
        this.thoiGianDangKy = java.util.Objects.requireNonNull(thoiGianDangKy, "Thời điểm đăng ký không được null.");
    }

    private static String batBuoc(String giaTri, String truong) {
        if (giaTri == null || giaTri.isBlank()) throw new IllegalArgumentException(truong + " không được để trống.");
        return giaTri.trim();
    }

    public String getMaYeuCau() { return maYeuCau; }
    public String getMaSuat() { return maSuat; }
    public String getTenKhach() { return tenKhach; }
    public String getSoDienThoai() { return soDienThoai; }
    public int getSoGhe() { return soGhe; }
    public LocalDateTime getThoiGianDangKy() { return thoiGianDangKy; }

    @Override
    public String toString() {
        return maYeuCau + " | " + tenKhach + " | " + soGhe + " ghế | "
                + thoiGianDangKy.toString().replace('T', ' ');
    }
}
