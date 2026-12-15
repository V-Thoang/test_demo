package thucnghiem;

import mohinh.SoDoGhe;
import mohinh.TrangThaiGhe;

import java.util.Random;

/** Sinh sơ đồ ngẫu nhiên để chạy thực nghiệm, không dùng trong nghiệp vụ đặt vé. */
public final class SinhDuLieu {
    private SinhDuLieu() { }

    public static SoDoGhe taoSoDo(int soHang, int soGheMoiHang, double tyLeDaDat, long seed) {
        if (tyLeDaDat < 0 || tyLeDaDat > 1) throw new IllegalArgumentException("Tỷ lệ ghế đã đặt phải nằm trong [0, 1].");
        SoDoGhe soDo = new SoDoGhe(soHang, soGheMoiHang);
        Random random = new Random(seed);
        for (int i = 0; i < soHang; i++) {
            for (int j = 0; j < soGheMoiHang; j++) {
                if (random.nextDouble() < tyLeDaDat) soDo.datTrangThai(i, j, TrangThaiGhe.DA_DAT);
            }
        }
        return soDo;
    }
}
