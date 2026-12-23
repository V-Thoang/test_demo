package nghiepvu;

import cautruc.BangBam;
import cautruc.HangDoi;
import mohinh.SoDoGhe;
import mohinh.SuatChieu;
import mohinh.TrangThaiGhe;
import mohinh.TrangThaiVe;
import mohinh.Ve;
import ngoaile.VeKhongHopLeException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

public class QuanLyDatVe {
    private final BangBam<String, SuatChieu> bangSuat;
    private final BangBam<String, Ve> bangVe;
    // Hàng đợi theo từng ghế cụ thể
    private final BangBam<String, HangDoi<YeuCauChoGhe>> bangHangChoTheoGhe;
    private int demVe;

    // Lưu thông tin khách đang đợi 1 ghế cụ thể
    private static class YeuCauChoGhe {
        final String maSuat;
        final String tenKhach;
        final String sdt;
        final String maGhe;

        YeuCauChoGhe(String maSuat, String tenKhach, String sdt, String maGhe) {
            this.maSuat = maSuat;
            this.tenKhach = tenKhach;
            this.sdt = sdt;
            this.maGhe = maGhe;
        }
    }

    public QuanLyDatVe(BangBam<String, SuatChieu> bangSuat, BangBam<String, Ve> bangVe) {
        this.bangSuat = bangSuat;
        this.bangVe = bangVe;
        this.bangHangChoTheoGhe = new BangBam<>();
        this.demVe = bangVe.size() + 1;
    }

    private String taoKeyGhe(String maSuat, String maGhe) {
        return maSuat.trim().toUpperCase() + "|" + maGhe.trim().toUpperCase();
    }

    // Quét và tự động hủy các vé DANG_GIU quá 5 phút của suất chiếu, đồng thời gọi hàng chờ theo ghế
    private void quetGiuQuaHan(String maSuat) {
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            return;
        }
        String maSuatChuan = maSuat.trim().toUpperCase();
        Object[] dsVe = bangVe.values();
        LocalDateTime bayGio = LocalDateTime.now();

        for (int i = 0; i < dsVe.length; i++) {
            Ve ve = (Ve) dsVe[i];
            if (ve == null) continue;
            if (!ve.getMaSuat().equalsIgnoreCase(maSuatChuan)) continue;
            if (ve.getTrangThai() != TrangThaiVe.DANG_GIU) continue;

            long soPhut = Duration.between(ve.getThoiGianDat(), bayGio).toMinutes();
            if (soPhut > 5) {
                ve.setTrangThai(TrangThaiVe.DA_HUY);
                int[] viTri = SoDoGhe.giaiMaGhe(ve.getMaGhe());
                sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.TRONG);

                String tb = xuLyHangChoChoGhe(sc, ve.getMaGhe());
                if (tb != null) {
                    System.out.println("[TỰ ĐỘNG HẾT HẠN 5 PHÚT] Vé " + ve.getMaVe() + " (ghế "
                            + ve.getMaGhe() + ") đã bị hủy. " + tb);
                }
            }
        }
    }

    // Dùng để nạp 6 khách hàng chờ mẫu vào đúng hàng chờ theo ghế mới
    public void themVaoHangChoMau(String maSuat, String tenKhach, String sdt, String maGhe) {
        String gheChuan = maGhe.trim().toUpperCase();
        String key = taoKeyGhe(maSuat, gheChuan);
        HangDoi<YeuCauChoGhe> hd = bangHangChoTheoGhe.get(key);
        if (hd == null) {
            hd = new HangDoi<>();
            bangHangChoTheoGhe.put(key, hd);
        }
        hd.offer(new YeuCauChoGhe(maSuat.trim().toUpperCase(), tenKhach, sdt, gheChuan));
    }

    private int demTongKhachChoTheoSuat(String maSuat) {
        int tong = 0;
        String tienTo = maSuat.trim().toUpperCase() + "|";
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            return 0;
        }
        SoDoGhe sd = sc.getSoDoGhe();
        for (int r = 0; r < sd.getSoHang(); r++) {
            for (int c = 0; c < sd.getSoCot(); c++) {
                String key = tienTo + SoDoGhe.taoMaGhe(r, c);
                HangDoi<YeuCauChoGhe> hd = bangHangChoTheoGhe.get(key);
                if (hd != null) {
                    tong += hd.size();
                }
            }
        }
        return tong;
    }

    // Tự động đặt vé cho người đầu tiên đang đợi đúng ghế vừa trống
    private String xuLyHangChoChoGhe(SuatChieu sc, String maGhe) {
        String key = taoKeyGhe(sc.getMaSuat(), maGhe);
        HangDoi<YeuCauChoGhe> hd = bangHangChoTheoGhe.get(key);
        if (hd == null || hd.isEmpty()) {
            return null;
        }

        YeuCauChoGhe yc = hd.poll();
        int[] viTri = SoDoGhe.giaiMaGhe(maGhe);
        SoDoGhe sd = sc.getSoDoGhe();
        String maVeMoi = String.format("VE%04d", demVe++);

        sd.setTrangThai(viTri[0], viTri[1], TrangThaiGhe.DA_DAT);
        Ve veMoi = new Ve(maVeMoi, sc.getMaSuat(), yc.tenKhach, yc.sdt,
                maGhe.trim().toUpperCase(), sc.getGiaCoBan(), LocalDateTime.now(), TrangThaiVe.DA_DAT);
        bangVe.put(maVeMoi, veMoi);

        return "Đã tự động đặt ghế " + maGhe + " cho khách hàng chờ " + yc.tenKhach
                + " (" + yc.sdt + ") | Mã vé mới: " + maVeMoi;
    }

    // In sơ đồ ghế một suất chiếu bằng StringBuilder
    public String laySoDoGheChuoi(String maSuat) {
        quetGiuQuaHan(maSuat);
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            return "Không tìm thấy suất chiếu: " + maSuat;
        }
        SoDoGhe sd = sc.getSoDoGhe();
        StringBuilder sb = new StringBuilder();
        sb.append("=== SƠ ĐỒ GHẾ ").append(sc.getTenPhim()).append(" (").append(maSuat).append(") ===\n");
        sb.append("   ");
        for (int c = 0; c < sd.getSoCot(); c++) {
            sb.append(String.format("%3d ", c + 1));
        }
        sb.append("\n");

        for (int r = 0; r < sd.getSoHang(); r++) {
            char hang = (char) ('A' + r);
            sb.append(hang).append(" | ");
            for (int c = 0; c < sd.getSoCot(); c++) {
                TrangThaiGhe tt = sd.getTrangThai(r, c);
                sb.append(" ").append(tt.getKyHieu()).append("  ");
            }
            sb.append("\n");
        }
        sb.append("Chú thích: [.] Trống | [X] Đã đặt | [?] Đang giữ\n");
        return sb.toString();
    }

    // Đề xuất k ghế trống liền nhau gần tâm phòng nhất (chưa đặt ngay)
    public String[] deXuatCumGhe(String maSuat, int k) {
        quetGiuQuaHan(maSuat);
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            throw new VeKhongHopLeException("Không tìm thấy suất chiếu: " + maSuat);
        }
        if (k <= 0) {
            throw new VeKhongHopLeException("Số lượng ghế k phải lớn hơn 0!");
        }
        SoDoGhe sd = sc.getSoDoGhe();
        int[] batDau = sd.timCumGheLienNhau(k);
        if (batDau == null) {
            return null;
        }
        String[] dsMaGhe = new String[k];
        for (int i = 0; i < k; i++) {
            dsMaGhe[i] = SoDoGhe.taoMaGhe(batDau[0], batDau[1] + i);
        }
        return dsMaGhe;
    }

    // Đặt 1 ghế (nếu đang giữ/đã đặt thì tự động đưa vào hàng chờ của ghế đó)
    public String datGheHoacCho(String maSuat, String tenKhach, String sdt, String maGhe) {
        quetGiuQuaHan(maSuat);
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            throw new VeKhongHopLeException("Không tìm thấy suất chiếu: " + maSuat);
        }
        SoDoGhe sd = sc.getSoDoGhe();
        String gheChuan = maGhe.trim().toUpperCase();
        int[] viTri = SoDoGhe.giaiMaGhe(gheChuan);
        int r = viTri[0];
        int c = viTri[1];

        if (r < 0 || r >= sd.getSoHang() || c < 0 || c >= sd.getSoCot()) {
            throw new VeKhongHopLeException("Mã ghế không hợp lệ: " + gheChuan);
        }

        // Nếu ghế đang bị giữ hoặc đã đặt -> đưa vào hàng chờ của đúng ghế đó
        if (sd.getTrangThai(r, c) != TrangThaiGhe.TRONG) {
            String key = taoKeyGhe(maSuat, gheChuan);
            HangDoi<YeuCauChoGhe> hd = bangHangChoTheoGhe.get(key);
            if (hd == null) {
                hd = new HangDoi<>();
                bangHangChoTheoGhe.put(key, hd);
            }
            hd.offer(new YeuCauChoGhe(maSuat, tenKhach, sdt, gheChuan));
            return "[HÀNG CHỜ] Ghế " + gheChuan + " hiện đang có người giữ/đặt (vị trí chờ #" + hd.size()
                    + "). Bạn sẽ được tự động đặt khi ghế trở về trạng thái TRỐNG.";
        }

        String maVe = String.format("VE%04d", demVe++);
        sd.setTrangThai(r, c, TrangThaiGhe.DA_DAT);
        Ve ve = new Ve(maVe, maSuat, tenKhach, sdt, gheChuan,
                sc.getGiaCoBan(), LocalDateTime.now(), TrangThaiVe.DA_DAT);
        bangVe.put(maVe, ve);
        return "Đặt vé thành công! " + ve;
    }

    // Hủy vé theo mã vé và tự động đặt cho người đầu hàng chờ của ghế vừa trống
    public String huyVe(String maVe) {
        Ve ve = bangVe.get(maVe);
        if (ve == null) {
            throw new VeKhongHopLeException("Không tìm thấy mã vé: " + maVe);
        }
        if (ve.getTrangThai() == TrangThaiVe.DA_HUY) {
            throw new VeKhongHopLeException("Vé này đã bị hủy trước đó!");
        }

        ve.setTrangThai(TrangThaiVe.DA_HUY);
        SuatChieu sc = bangSuat.get(ve.getMaSuat());
        if (sc != null) {
            int[] viTri = SoDoGhe.giaiMaGhe(ve.getMaGhe());
            sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.TRONG);

            String thongBaoCho = xuLyHangChoChoGhe(sc, ve.getMaGhe());
            if (thongBaoCho != null) {
                return "Đã hủy vé " + maVe + " (ghế " + ve.getMaGhe() + "). " + thongBaoCho;
            }
        }
        return "Đã hủy vé " + maVe + " thành công.";
    }

    public Ve timVe(String maVe) {
        return bangVe.get(maVe);
    }

    // Giữ ghế tạm thời trong 5 phút
    public Ve giuGheTam(String maSuat, String tenKhach, String sdt, String maGhe) {
        quetGiuQuaHan(maSuat);
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            throw new VeKhongHopLeException("Không tìm thấy suất chiếu: " + maSuat);
        }
        SoDoGhe sd = sc.getSoDoGhe();
        String gheChuan = maGhe.trim().toUpperCase();
        int[] viTri = SoDoGhe.giaiMaGhe(gheChuan);
        int r = viTri[0];
        int c = viTri[1];

        if (r < 0 || r >= sd.getSoHang() || c < 0 || c >= sd.getSoCot()) {
            throw new VeKhongHopLeException("Mã ghế không hợp lệ: " + gheChuan);
        }
        if (sd.getTrangThai(r, c) != TrangThaiGhe.TRONG) {
            throw new VeKhongHopLeException("Ghế " + gheChuan + " không trống để giữ!");
        }

        String maVe = String.format("VE%04d", demVe++);
        sd.setTrangThai(r, c, TrangThaiGhe.DANG_GIU);
        Ve ve = new Ve(maVe, maSuat, tenKhach, sdt, gheChuan,
                sc.getGiaCoBan(), LocalDateTime.now(), TrangThaiVe.DANG_GIU);
        bangVe.put(maVe, ve);
        return ve;
    }

    // Xác nhận vé đang giữ (nếu quá 5 phút thì tự động hủy và đặt cho người đang đợi ghế đó)
    public String xacNhanVe(String maVe) {
        Ve ve = bangVe.get(maVe);
        if (ve == null) {
            throw new VeKhongHopLeException("Không tìm thấy mã vé: " + maVe);
        }
        if (ve.getTrangThai() != TrangThaiVe.DANG_GIU) {
            throw new VeKhongHopLeException("Vé " + maVe + " không ở trạng thái DANG_GIU!");
        }

        SuatChieu sc = bangSuat.get(ve.getMaSuat());
        long soPhut = Duration.between(ve.getThoiGianDat(), LocalDateTime.now()).toMinutes();
        int[] viTri = SoDoGhe.giaiMaGhe(ve.getMaGhe());

        if (soPhut > 5) {
            ve.setTrangThai(TrangThaiVe.DA_HUY);
            if (sc != null) {
                sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.TRONG);
                String thongBaoCho = xuLyHangChoChoGhe(sc, ve.getMaGhe());
                if (thongBaoCho != null) {
                    return "Vé " + maVe + " đã quá hạn 5 phút (" + soPhut + " phút). Đã hủy và " + thongBaoCho;
                }
            }
            return "Vé " + maVe + " đã quá hạn 5 phút (" + soPhut + " phút). Đã tự động hủy và nhả ghế!";
        }

        ve.setTrangThai(TrangThaiVe.DA_DAT);
        if (sc != null) {
            sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.DA_DAT);
        }
        return "Xác nhận thanh toán thành công cho vé " + maVe + " (ghế " + ve.getMaGhe() + ")!";
    }

    // Thống kê tỉ lệ lấp đầy của 1 suất chiếu
    public String thongKeTiLeLapDay(String maSuat) {
        quetGiuQuaHan(maSuat);
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            return "Không tìm thấy suất chiếu: " + maSuat;
        }
        int daDat = sc.getSoDoGhe().demGheDaDat();
        int dangGiu = sc.getSoDoGhe().demGheDangGiu();
        int tong = sc.getPhong().getTongSoGhe();
        int trong = sc.getSoDoGhe().demGheTrong();
        double tiLe = (tong == 0) ? 0.0 : (daDat * 100.0 / tong);

        StringBuilder sb = new StringBuilder();
        sb.append("=== THỐNG KÊ SUẤT ").append(maSuat).append(" ===\n");
        sb.append("Phim: ").append(sc.getTenPhim()).append("\n");
        sb.append("Phòng: ").append(sc.getPhong().getTenPhong()).append("\n");
        sb.append("Ghế đã đặt: ").append(daDat).append(" / ").append(tong).append("\n");
        sb.append("Ghế đang giữ: ").append(dangGiu).append("\n");
        sb.append("Ghế trống: ").append(trong).append("\n");
        sb.append(String.format(Locale.US, "Tỉ lệ lấp đầy: %.2f%%\n", tiLe));
        sb.append("Số khách đang chờ theo ghế: ").append(demTongKhachChoTheoSuat(maSuat)).append("\n");
        return sb.toString();
    }
}