package mohinh;

/** Trạng thái lưu cho từng ô trong mảng sơ đồ ghế. */
public enum TrangThaiGhe {
    TRONG("[ ]", "Ghế trống"),
    DA_DAT("[X]", "Đã đặt"),
    DANG_GIU("[G]", "Đang được giữ tạm");

    private final String kyHieu;
    private final String moTa;

    TrangThaiGhe(String kyHieu, String moTa) {
        this.kyHieu = kyHieu;
        this.moTa = moTa;
    }

    public String getKyHieu() {
        return kyHieu;
    }

    public String getMoTa() {
        return moTa;
    }
}
