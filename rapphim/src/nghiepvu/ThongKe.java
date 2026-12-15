package nghiepvu;

import mohinh.SuatChieu;
import mohinh.TrangThaiGhe;

public final class ThongKe {
    private ThongKe() { }

    public static BaoCao tinh(SuatChieu suatChieu, int soYeuCauCho) {
        int tong = suatChieu.getSoDoGhe().getTongSoGhe();
        int daDat = suatChieu.getSoDoGhe().demTrangThai(TrangThaiGhe.DA_DAT);
        int dangGiu = suatChieu.getSoDoGhe().demTrangThai(TrangThaiGhe.DANG_GIU);
        int trong = suatChieu.getSoDoGhe().demTrangThai(TrangThaiGhe.TRONG);
        double tyLe = tong == 0 ? 0 : daDat * 100.0 / tong;
        return new BaoCao(tong, daDat, dangGiu, trong, soYeuCauCho, tyLe);
    }

    public record BaoCao(int tongSoGhe, int soGheDaDat, int soGheDangGiu,
                         int soGheTrong, int soYeuCauCho, double tyLeLapDay) { }
}
