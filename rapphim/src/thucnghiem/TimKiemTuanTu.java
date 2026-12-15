package thucnghiem;

import mohinh.Ve;

import java.util.List;
import java.util.Optional;

/** Tìm vé tuyến tính làm mốc so sánh với tra cứu trung bình O(1) bằng bảng băm. */
public final class TimKiemTuanTu {
    private TimKiemTuanTu() { }

    public static Optional<Ve> timVeTheoMa(List<Ve> danhSachVe, String maVe) {
        if (danhSachVe == null || maVe == null) return Optional.empty();
        for (Ve ve : danhSachVe) {
            if (ve.getMaVe().equalsIgnoreCase(maVe.trim())) return Optional.of(ve);
        }
        return Optional.empty();
    }
}
