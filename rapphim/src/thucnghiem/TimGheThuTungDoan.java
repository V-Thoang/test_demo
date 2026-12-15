package thucnghiem;

import mohinh.CumGhe;
import mohinh.SoDoGhe;
import mohinh.TrangThaiGhe;

import java.util.Optional;

/** Thuật toán đối chứng duyệt lại từng ghế trong mỗi cửa sổ; độ phức tạp O(m × n × k). */
public final class TimGheThuTungDoan {
    private TimGheThuTungDoan() { }

    public static Optional<CumGhe> tim(SoDoGhe soDo, int k) {
        if (soDo == null) throw new IllegalArgumentException("Sơ đồ ghế không được null.");
        if (k < 1 || k > soDo.getSoGheMoiHang()) throw new IllegalArgumentException("Giá trị k không hợp lệ.");
        CumGhe totNhat = null;
        long min = Long.MAX_VALUE;
        for (int hang = 0; hang < soDo.getSoHang(); hang++) {
            for (int cot = 0; cot <= soDo.getSoGheMoiHang() - k; cot++) {
                boolean trong = true;
                for (int offset = 0; offset < k; offset++) {
                    if (soDo.getTrangThai(hang, cot + offset) != TrangThaiGhe.TRONG) {
                        trong = false;
                        break;
                    }
                }
                if (!trong) continue;
                long dh = 2L * hang - (soDo.getSoHang() - 1L);
                long dc = 2L * cot + k - 1L - (soDo.getSoGheMoiHang() - 1L);
                long d2 = dh * dh + dc * dc;
                if (d2 < min) {
                    min = d2;
                    totNhat = new CumGhe(hang, cot, k);
                }
            }
        }
        return Optional.ofNullable(totNhat);
    }
}
