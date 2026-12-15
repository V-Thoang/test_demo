package mohinh;

import java.time.LocalDateTime;
import java.util.Objects;

/** Một suất chiếu có sơ đồ ghế riêng, kể cả khi dùng cùng một phòng. */
public class SuatChieu {
    private final String maSuat;
    private String tenPhim;
    private final LocalDateTime thoiGianChieu;
    private final PhongChieu phongChieu;
    private final SoDoGhe soDoGhe;

    public SuatChieu(String maSuat, String tenPhim, LocalDateTime thoiGianChieu, PhongChieu phongChieu) {
        if (maSuat == null || maSuat.isBlank()) throw new IllegalArgumentException("Mã suất chiếu không được trống.");
        if (tenPhim == null || tenPhim.isBlank()) throw new IllegalArgumentException("Tên phim không được trống.");
        this.maSuat = maSuat.trim().toUpperCase(java.util.Locale.ROOT);
        this.tenPhim = tenPhim.trim();
        this.thoiGianChieu = Objects.requireNonNull(thoiGianChieu, "Thời gian chiếu không được null.");
        this.phongChieu = Objects.requireNonNull(phongChieu, "Phòng chiếu không được null.");
        this.soDoGhe = new SoDoGhe(phongChieu.getSoHang(), phongChieu.getSoGheMoiHang());
    }

    public String getMaSuat() { return maSuat; }
    public String getTenPhim() { return tenPhim; }
    public void capNhatTenPhim(String tenPhim) {
        if (tenPhim == null || tenPhim.isBlank()) throw new IllegalArgumentException("Tên phim không được trống.");
        this.tenPhim = tenPhim.trim();
    }
    public LocalDateTime getThoiGianChieu() { return thoiGianChieu; }
    public PhongChieu getPhongChieu() { return phongChieu; }
    public SoDoGhe getSoDoGhe() { return soDoGhe; }

    @Override
    public String toString() {
        return maSuat + " | " + tenPhim + " | " + thoiGianChieu.toString().replace('T', ' ')
                + " | " + phongChieu.getTenPhong();
    }
}
