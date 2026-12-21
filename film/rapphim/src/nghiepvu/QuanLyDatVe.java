package nghiepvu;

import cautruc.BangBam;
import mohinh.LuotCho;
import mohinh.SoDoGhe;
import mohinh.SuatChieu;
import mohinh.TrangThaiGhe;
import mohinh.TrangThaiVe;
import mohinh.Ve;
import ngoaile.HetGheException;
import ngoaile.VeKhongHopLeException;

import java.time.LocalDateTime;

public class QuanLyDatVe{
    private final BangBam<String, SuatChieu> bangSuat;
    private final BangBam<String, Ve> bangVe;
    private int demVe;
    private int demLuotCho;

    public QuanLyDatVe(BangBam<String, SuatChieu> bangSuat, BangBam<String, Ve> bangVe){
        this.bangSuat = bangSuat;
        this.bangVe = bangVe;
        this.demVe = bangVe.size() + 1;
        this.demLuotCho = 100;
    }

    //In sơ đồ ghế một suất chiếu bằng StringBuilder
    public String laySoDoGheChuoi(String maSuat){
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null){
            return "Không tìm thấy suất chiếu: " +maSuat;
        }
        SoDoGhe sd = sc.getSoDoGhe();
        StringBuilder sb = new StringBuilder();
        sb.append("=== SƠ ĐỒ GHẾ ===").append(" ").append(sc.getTenPhim()).append(" (").append(maSuat).append(") ===\n");
        sb.append("   ");
        for (int c = 0; c < sd.getSoCot(); c++){
            sb.append(String.format("%3d ", c + 1));
        }
        sb.append("\n");

        for (int r = 0; r < sd.getSoHang(); r++){
            char hang = (char) ('A' + r);
            sb.append(hang).append(" | ");
            for (int c = 0; c < sd.getSoCot(); c++){
                TrangThaiGhe tt = sd.getTrangThai(r, c);
                sb.append(" ").append(tt.getKyHieu()).append("  ");
            }
            sb.append("\n");
        }
        sb.append("Chú thích: [.] Trống | [X] Đã đặt| [?] Đang giữ\n");
        return sb.toString();
    }

    //Đặt 1 vé theo mã ghế cụ thể
    public Ve datVe(String maSuat, String tenKhach, String sdt, String maGhe){
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null){
            throw new VeKhongHopLeException("Không tìm thấy suất chiếu: " + maSuat);
        }
        SoDoGhe sd = sc.getSoDoGhe();
        int[] viTri = SoDoGhe.giaiMaGhe(maGhe);
        int r = viTri[0];
        int c= viTri[1];

        if (r < 0 || r >= sd.getSoHang() || c < 0 || c >= sd.getSoCot()){
            throw new VeKhongHopLeException("Mã ghế không hợp lệ: " + maGhe);
        }
        if (sd.getTrangThai(r, c) != TrangThaiGhe.TRONG){
            throw new HetGheException("Ghế " + maGhe + " đã có người đặt hoặc đang giữ!");
        }

        String maVe = String.format("VE%04d", demVe++);
        sd.setTrangThai(r, c, TrangThaiGhe.DA_DAT);
        Ve ve = new Ve(maVe, maSuat, tenKhach, sdt, maGhe.trim().toUpperCase(), sc.getGiaCoBan(), LocalDateTime.now(), TrangThaiVe.DA_DAT);
        bangVe.put(maVe, ve);
        return ve;
    }

    //Đặt k ghế liền nhau gần tâm phòng nhất
    public Ve[] datCumGheLienNhau(String maSuat, String tenKhach, String sdt, int k){
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            throw new VeKhongHopLeException("Không tìm thấy suất chiếu: " + maSuat);
        }
        SoDoGhe sd = sc.getSoDoGhe();
        int[] batDau = sd.timCumGheLienNhau(k);
        if (batDau == null) {
            String maLuot = String.format("LC%03d", demLuotCho++);
            LuotCho lc = new LuotCho(maLuot, maSuat, tenKhach, sdt, k, true, LocalDateTime.now());
            sc.getHangCho().offer(lc);
            throw new HetGheException("Không đủ " + k + " ghế liền nhau. Đang xếp khách vào hàng chờ: " + maLuot);
        }

        Ve[] dsVe = new Ve[k];
        int r = batDau[0];
        int cStart = batDau[1];
        for (int i = 0; i < k; i++){
            String maGhe = SoDoGhe.taoMaGhe(r, cStart + i);
            dsVe[i] = datVe(maSuat, tenKhach, sdt, maGhe);
        }
        return dsVe;
    }

    //Hủy vé theo mã vé và tự động thông báo người đầu hàng chờ (nếu có)
    public String huyVe(String maVe){
        Ve ve = bangVe.get(maVe);
        if (ve == null){
            throw new VeKhongHopLeException("Không tìm thấy mã vé: " + maVe);
        }
        if (ve.getTrangThai() == TrangThaiVe.DA_HUY){
            throw new VeKhongHopLeException("Vé này đã bị hủy trước đó!");
        }

        ve.setTrangThai(TrangThaiVe.DA_HUY);
        SuatChieu sc = bangSuat.get(ve.getMaSuat());
        if (sc != null){
            int[] viTri = SoDoGhe.giaiMaGhe(ve.getMaGhe());
            sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.TRONG);

            if (!sc.getHangCho().isEmpty()){
                LuotCho nguoiDau = sc.getHangCho().peek();
                if (sc.getSoDoGhe().demGheTrong() >= nguoiDau.getSoGheMuonDat()){
                    sc.getHangCho().poll();
                    return "Đã hủy vé " + maVe + " (ghế " + ve.getMaGhe() + "). " + "Tự động gọi hàng chờ: " + nguoiDau.getTenKhach() + " (" + nguoiDau.getSoDienThoai() + ")";
                }
            }
        }
        return "Đã hủy vé " + maVe + " thành công";
    }
    public Ve timVe(String maVe){

        return bangVe.get(maVe);
    }

    //Giữ ghế tạm thời trong 5 phút ( yêu cầu cao )
    public Ve giuGheTam(String maSuat, String tenKhach, String sdt, String maGhe) {
        SuatChieu sc = bangSuat.get(maSuat);
        if (sc == null) {
            throw new VeKhongHopLeException("Không tìm thấy suất chiếu: " + maSuat);
        }
        SoDoGhe sd = sc.getSoDoGhe();
        int[] viTri = SoDoGhe.giaiMaGhe(maGhe);
        int r = viTri[0];
        int c = viTri[1];

        if (r < 0 || r >= sd.getSoHang() || c < 0 || c >= sd.getSoCot()) {
            throw new VeKhongHopLeException("Mã ghế không hợp lệ: " + maGhe);
        }
        if (sd.getTrangThai(r, c) != TrangThaiGhe.TRONG) {
            throw new HetGheException("Ghế " + maGhe + " không trống để giữ!");
        }

        String maVe = String.format("VE%04d", demVe++);
        sd.setTrangThai(r, c, TrangThaiGhe.DANG_GIU);
        Ve ve = new Ve(maVe, maSuat, tenKhach, sdt, maGhe.trim().toUpperCase(),
                sc.getGiaCoBan(), LocalDateTime.now(), TrangThaiVe.DANG_GIU);
        bangVe.put(maVe, ve);
        return ve;
    }

    //Xác nhận vé đang giữ ( trong 5 phút) ( yêu cầu cao )
    public String xacNhanVe(String maVe) {
        Ve ve = bangVe.get(maVe);
        if (ve == null) {
            throw new VeKhongHopLeException("Không tìm thấy mã vé: " + maVe);
        }
        if (ve.getTrangThai() != TrangThaiVe.DANG_GIU) {
            throw new VeKhongHopLeException("Vé " + maVe + " không ở trạng thái DANG_GIU!");
        }

        SuatChieu sc = bangSuat.get(ve.getMaSuat());
        long soPhut = java.time.Duration.between(ve.getThoiGianDat(), LocalDateTime.now()).toMinutes();
        int[] viTri = SoDoGhe.giaiMaGhe(ve.getMaGhe());

        if (soPhut > 5) {
            ve.setTrangThai(TrangThaiVe.DA_HUY);
            if (sc != null) {
                sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.TRONG);
            }
            return "Vé " + maVe + " đã quá hạn 5 phút (" + soPhut + " phút). Đã tự động hủy và nhả ghế!";
        }

        ve.setTrangThai(TrangThaiVe.DA_DAT);
        if (sc != null) {
            sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.DA_DAT);
        }
        return "Xác nhận thanh toán thành công cho vé " + maVe + " (ghế " + ve.getMaGhe() + ")!";
    }

    //7. Thống kê tỉ lệ lấp đầy của 1 suất chiếu ( yêu cầu cao)
    public String thongKeTiLeLapDay(String maSuat) {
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
        sb.append(String.format(java.util.Locale.US, "Tỉ lệ lấp đầy: %.2f%%\n", tiLe));
        sb.append("Số khách đang chờ: ").append(sc.getHangCho().size()).append("\n");
        return sb.toString();
    }
}