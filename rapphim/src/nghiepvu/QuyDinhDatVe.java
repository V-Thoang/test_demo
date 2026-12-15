package nghiepvu;

import java.util.Locale;

/** Các giới hạn nghiệp vụ tập trung tại một nơi để dễ giải thích và điều chỉnh. */
public final class QuyDinhDatVe {
    public static final int THOI_GIAN_GIU_PHUT = 5;
    public static final int SO_HANG_CHO_TOI_DA = 1000;

    private QuyDinhDatVe() { }

    public static String chuanHoaTen(String tenKhach) {
        if (tenKhach == null || tenKhach.isBlank()) throw new IllegalArgumentException("Vui lòng nhập tên khách hàng.");
        String ketQua = tenKhach.trim().replaceAll("\\s+", " ");
        if (ketQua.length() > 80) throw new IllegalArgumentException("Tên khách hàng không được dài quá 80 ký tự.");
        return ketQua;
    }

    public static String chuanHoaSoDienThoai(String soDienThoai) {
        if (soDienThoai == null || soDienThoai.isBlank()) return "";
        String ketQua = soDienThoai.trim();
        if (ketQua.length() > 24) throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        return ketQua;
    }

    public static String chuanHoaMa(String ma) {
        if (ma == null || ma.isBlank()) throw new IllegalArgumentException("Mã không được để trống.");
        return ma.trim().toUpperCase(Locale.ROOT);
    }
}
