package mohinh;

import java.util.Objects;

/** Thông tin phòng và kích thước sơ đồ ghế chuẩn của phòng. */
public class PhongChieu {
    private final String maPhong;
    private final String tenPhong;
    private final int soHang;
    private final int soGheMoiHang;

    public PhongChieu(String maPhong, String tenPhong, int soHang, int soGheMoiHang) {
        this.maPhong = batBuoc(maPhong, "Mã phòng").toUpperCase();
        this.tenPhong = batBuoc(tenPhong, "Tên phòng");
        if (soHang < 1 || soGheMoiHang < 1) {
            throw new IllegalArgumentException("Phòng phải có ít nhất một hàng và một ghế mỗi hàng.");
        }
        if (soHang > 100 || soGheMoiHang > 200) {
            throw new IllegalArgumentException("Kích thước phòng tối đa là 100 hàng × 200 ghế mỗi hàng.");
        }
        this.soHang = soHang;
        this.soGheMoiHang = soGheMoiHang;
    }

    private static String batBuoc(String giaTri, String tenTruong) {
        Objects.requireNonNull(giaTri, tenTruong + " không được null.");
        String daCat = giaTri.trim();
        if (daCat.isEmpty()) {
            throw new IllegalArgumentException(tenTruong + " không được để trống.");
        }
        return daCat;
    }

    public String getMaPhong() { return maPhong; }
    public String getTenPhong() { return tenPhong; }
    public int getSoHang() { return soHang; }
    public int getSoGheMoiHang() { return soGheMoiHang; }
    public int getTongSoGhe() { return soHang * soGheMoiHang; }

    @Override
    public String toString() {
        return tenPhong + " (" + maPhong + ", " + soHang + " hàng × " + soGheMoiHang + " ghế)";
    }
}
