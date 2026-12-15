package nghiepvu;

import cautruc.BangBam;
import cautruc.HangDoi;
import dulieu_io.DocDuLieu;
import mohinh.CumGhe;
import mohinh.GiuGheTam;
import mohinh.LuotCho;
import mohinh.PhongChieu;
import mohinh.SoDoGhe;
import mohinh.SuatChieu;
import mohinh.TrangThaiGhe;
import mohinh.Ve;
import ngoaile.HetGheException;
import ngoaile.RapPhimException;
import ngoaile.VeKhongHopLeException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Nghiệp vụ đặt vé. Mọi thay đổi ghế được đồng bộ trong một phương thức để tránh đặt trùng. */
public class QuanLyDatVe implements AutoCloseable {
    private static final String FILE_PHONG = "phong.csv";
    private static final String FILE_SUAT = "suat.csv";
    private static final String FILE_VE = "ve.csv";
    private static final String FILE_HANG_CHO = "hangcho.csv";
    private static final String FILE_GIU = "giu.csv";

    private static final List<String> COT_PHONG = List.of("maPhong", "tenPhong", "soHang", "soGheMoiHang");
    private static final List<String> COT_SUAT = List.of("maSuat", "tenPhim", "thoiGianChieu", "maPhong");
    private static final List<String> COT_VE = List.of("maVe", "maSuat", "tenKhach", "soDienThoai", "danhSachGhe", "thoiGianDat");
    private static final List<String> COT_CHO = List.of("maYeuCau", "maSuat", "tenKhach", "soDienThoai", "soGhe", "thoiGianDangKy");
    private static final List<String> COT_GIU = List.of("maGiu", "maSuat", "tenKhach", "soDienThoai", "danhSachGhe", "thoiGianBatDau", "hetHan");
    private static final List<LocalTime> GIO_SUAT_MAU = List.of(
            LocalTime.of(9, 0), LocalTime.of(14, 0), LocalTime.of(19, 0));
    private static final List<String> PHIM_MAU = List.of(
            "Mẹ Mìn", "Con Mắt Thứ 3", "Trại Giam Hạnh Phúc");
    private static final List<String> PHIM_MAU_CU = List.of(
            "Hành trình bí ẩn", "Thành phố tương lai", "Khu rừng kỳ diệu");

    private final DocDuLieu khoDuLieu;
    private final Clock dongHo;
    private final List<PhongChieu> danhSachPhong = new ArrayList<>();
    private final List<SuatChieu> danhSachSuat = new ArrayList<>();
    private final BangBam<String, Ve> bangVe = new BangBam<>();
    private final BangBam<String, GiuGheTam> bangGiu = new BangBam<>();
    private final BangBam<String, HangDoi<LuotCho>> hangChoTheoSuat = new BangBam<>();
    private final ScheduledExecutorService boDemHetHan;
    private long soVeTiepTheo = 1;
    private long soYeuCauTiepTheo = 1;
    private long soGiuTiepTheo = 1;
    private long soSuatMauTiepTheo = 1;
    private boolean daDong;

    public QuanLyDatVe(DocDuLieu khoDuLieu) {
        this(khoDuLieu, Clock.systemDefaultZone(), true);
    }

    /** Constructor có Clock và tùy chọn bộ đếm để các thuật toán có thể được kiểm tra độc lập. */
    public QuanLyDatVe(DocDuLieu khoDuLieu, Clock dongHo, boolean batDauBoDem) {
        this.khoDuLieu = java.util.Objects.requireNonNull(khoDuLieu, "Kho dữ liệu không được null.");
        this.dongHo = java.util.Objects.requireNonNull(dongHo, "Đồng hồ không được null.");
        napDuLieu();
        taoDuLieuMauNeuCan();
        boolean daCapVeCho = false;
        for (SuatChieu suat : danhSachSuat) daCapVeCho |= !xetHangChoNoiBo(suat.getMaSuat()).isEmpty();
        if (daCapVeCho) luuToanBo();
        if (batDauBoDem) {
            boDemHetHan = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "kiem-tra-ghe-giu-tam");
                thread.setDaemon(true);
                return thread;
            });
            boDemHetHan.scheduleAtFixedRate(this::xuLyHetHanNen, 1, 1, TimeUnit.SECONDS);
        } else {
            boDemHetHan = null;
        }
    }

    public synchronized List<PhongChieu> layDanhSachPhong() {
        capNhatHetHanVaGhi();
        return danhSachPhong.stream().sorted(Comparator.comparing(PhongChieu::getMaPhong)).toList();
    }

    public synchronized List<SuatChieu> layDanhSachSuatChieu() {
        capNhatHetHanVaGhi();
        return danhSachSuat.stream().sorted(Comparator.comparing(SuatChieu::getThoiGianChieu)
                .thenComparing(SuatChieu::getMaSuat)).toList();
    }

    public synchronized Optional<PhongChieu> timPhongChieu(String maPhong) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maPhong);
        return danhSachPhong.stream().filter(p -> p.getMaPhong().equals(ma)).findFirst();
    }

    public synchronized Optional<SuatChieu> timSuatChieu(String maSuat) {
        capNhatHetHanVaGhi();
        return timSuatNoiBo(maSuat);
    }

    public synchronized void themPhong(String maPhong, String tenPhong, int soHang, int soGheMoiHang) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maPhong);
        if (timPhongNoiBo(ma).isPresent()) throw new RapPhimException("Mã phòng " + ma + " đã tồn tại.");
        danhSachPhong.add(new PhongChieu(ma, tenPhong, soHang, soGheMoiHang));
        luuToanBo();
    }

    public synchronized SuatChieu themSuatChieu(String maSuat, String tenPhim,
                                                LocalDateTime thoiGianChieu, String maPhong) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maSuat);
        if (timSuatNoiBo(ma).isPresent()) throw new RapPhimException("Mã suất " + ma + " đã tồn tại.");
        if (thoiGianChieu == null || !thoiGianChieu.isAfter(LocalDateTime.now(dongHo))) {
            throw new IllegalArgumentException("Thời gian suất chiếu phải ở tương lai.");
        }
        PhongChieu phong = timPhongNoiBo(maPhong)
                .orElseThrow(() -> new RapPhimException("Không tìm thấy phòng " + maPhong + "."));
        for (SuatChieu suat : danhSachSuat) {
            if (suat.getPhongChieu().getMaPhong().equals(phong.getMaPhong())
                    && suat.getThoiGianChieu().equals(thoiGianChieu)) {
                throw new RapPhimException("Phòng này đã có suất chiếu vào thời điểm đó.");
            }
        }
        SuatChieu moi = new SuatChieu(ma, tenPhim, thoiGianChieu, phong);
        danhSachSuat.add(moi);
        hangChoTheoSuat.put(ma, new HangDoi<>());
        luuToanBo();
        return moi;
    }

    /** Bổ sung các suất mẫu sáng, chiều, tối còn thiếu cho một phòng. */
    public synchronized List<SuatChieu> themBaSuatMauChoPhong(String maPhong) {
        capNhatHetHanVaGhi();
        PhongChieu phong = timPhongNoiBo(maPhong)
                .orElseThrow(() -> new RapPhimException("Không tìm thấy phòng " + maPhong + "."));
        List<SuatChieu> daThem = themBaSuatMauNoiBo(phong);
        if (!daThem.isEmpty()) luuToanBo();
        return List.copyOf(daThem);
    }

    /** Đặt một vé cho k ghế trống liền nhau gần tâm phòng nhất. */
    public synchronized Ve datVe(String maSuat, String tenKhach, String soDienThoai, int soGhe) {
        capNhatHetHanVaGhi();
        SuatChieu suat = yeuCauSuatConHieuLuc(maSuat);
        kiemTraSoGhe(soGhe, suat);
        String ten = QuyDinhDatVe.chuanHoaTen(tenKhach);
        String dienThoai = QuyDinhDatVe.chuanHoaSoDienThoai(soDienThoai);
        CumGhe cum = suat.getSoDoGhe().timCumGheTrongGanTam(soGhe)
                .orElseThrow(() -> new HetGheException("Không có " + soGhe + " ghế trống liền nhau cho suất " + maSuat + "."));
        Ve ve = taoVe(suat, ten, dienThoai, cum.maGhe());
        suat.getSoDoGhe().datTrangThai(ve.getDanhSachGhe(), TrangThaiGhe.DA_DAT);
        bangVe.put(ve.getMaVe(), ve);
        luuToanBo();
        return ve;
    }

    public synchronized LuotCho dangKyCho(String maSuat, String tenKhach, String soDienThoai, int soGhe) {
        capNhatHetHanVaGhi();
        SuatChieu suat = yeuCauSuatConHieuLuc(maSuat);
        kiemTraSoGhe(soGhe, suat);
        HangDoi<LuotCho> hang = layHangChoNoiBo(suat.getMaSuat());
        if (hang.isEmpty() && suat.getSoDoGhe().timCumGheTrongGanTam(soGhe).isPresent()) {
            throw new RapPhimException("Suất này vẫn còn cụm ghế phù hợp. Hãy đặt vé trực tiếp.");
        }
        if (hang.size() >= QuyDinhDatVe.SO_HANG_CHO_TOI_DA) throw new HetGheException("Danh sách chờ của suất này đã đầy.");
        LuotCho luot = new LuotCho(taoMa("YC-", soYeuCauTiepTheo++), suat.getMaSuat(),
                QuyDinhDatVe.chuanHoaTen(tenKhach), QuyDinhDatVe.chuanHoaSoDienThoai(soDienThoai),
                soGhe, LocalDateTime.now(dongHo));
        hang.enqueue(luot);
        luuToanBo();
        return luot;
    }

    /** Hủy vé, giải phóng toàn bộ ghế và xét các yêu cầu FIFO đang chờ. */
    public synchronized List<Ve> huyVe(String maVe) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maVe);
        Ve ve = bangVe.get(ma);
        if (ve == null) throw new VeKhongHopLeException("Không tìm thấy vé " + ma + " hoặc vé đã bị hủy.");
        SuatChieu suat = timSuatNoiBo(ve.getMaSuat())
                .orElseThrow(() -> new RapPhimException("Dữ liệu vé tham chiếu đến suất chiếu không tồn tại."));
        ve.huy();
        bangVe.remove(ma);
        suat.getSoDoGhe().datTrangThai(ve.getDanhSachGhe(), TrangThaiGhe.TRONG);
        List<Ve> veTuDongCap = xetHangChoNoiBo(suat.getMaSuat());
        luuToanBo();
        return veTuDongCap;
    }

    public synchronized Optional<Ve> timVe(String maVe) {
        capNhatHetHanVaGhi();
        if (maVe == null || maVe.isBlank()) return Optional.empty();
        return Optional.ofNullable(bangVe.get(QuyDinhDatVe.chuanHoaMa(maVe)));
    }

    public synchronized List<Ve> layDanhSachVe() {
        capNhatHetHanVaGhi();
        return bangVe.values().stream().sorted(Comparator.comparing(Ve::getMaVe)).toList();
    }

    public synchronized GiuGheTam giuGheTam(String maSuat, String tenKhach, String soDienThoai, int soGhe) {
        capNhatHetHanVaGhi();
        SuatChieu suat = yeuCauSuatConHieuLuc(maSuat);
        kiemTraSoGhe(soGhe, suat);
        CumGhe cum = suat.getSoDoGhe().timCumGheTrongGanTam(soGhe)
                .orElseThrow(() -> new HetGheException("Không có " + soGhe + " ghế trống liền nhau để giữ."));
        LocalDateTime batDau = LocalDateTime.now(dongHo);
        GiuGheTam giu = new GiuGheTam(taoMa("GHE-", soGiuTiepTheo++), suat.getMaSuat(),
                QuyDinhDatVe.chuanHoaTen(tenKhach), QuyDinhDatVe.chuanHoaSoDienThoai(soDienThoai),
                cum.maGhe(), batDau, batDau.plusMinutes(QuyDinhDatVe.THOI_GIAN_GIU_PHUT));
        suat.getSoDoGhe().datTrangThai(giu.getDanhSachGhe(), TrangThaiGhe.DANG_GIU);
        bangGiu.put(giu.getMaGiu(), giu);
        luuToanBo();
        return giu;
    }

    public synchronized Ve xacNhanGiuGhe(String maGiu) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maGiu);
        GiuGheTam giu = bangGiu.get(ma);
        if (giu == null) throw new HetGheException("Mã giữ ghế không tồn tại hoặc thời hạn 5 phút đã hết.");
        SuatChieu suat = yeuCauSuatConHieuLuc(giu.getMaSuat());
        for (String maGhe : giu.getDanhSachGhe()) {
            int[] toaDo = suat.getSoDoGhe().toaDoGhe(maGhe);
            if (suat.getSoDoGhe().getTrangThai(toaDo[0], toaDo[1]) != TrangThaiGhe.DANG_GIU) {
                throw new HetGheException("Ghế giữ tạm đã thay đổi trạng thái; vui lòng tạo lượt giữ mới.");
            }
        }
        Ve ve = taoVe(suat, giu.getTenKhach(), giu.getSoDienThoai(), giu.getDanhSachGhe());
        suat.getSoDoGhe().datTrangThai(giu.getDanhSachGhe(), TrangThaiGhe.DA_DAT);
        bangVe.put(ve.getMaVe(), ve);
        bangGiu.remove(ma);
        luuToanBo();
        return ve;
    }

    public synchronized List<Ve> huyGiuGhe(String maGiu) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maGiu);
        GiuGheTam giu = bangGiu.remove(ma);
        if (giu == null) throw new RapPhimException("Không tìm thấy lượt giữ ghế " + ma + ".");
        SuatChieu suat = timSuatNoiBo(giu.getMaSuat())
                .orElseThrow(() -> new RapPhimException("Lượt giữ tham chiếu đến suất chiếu không tồn tại."));
        suat.getSoDoGhe().datTrangThai(giu.getDanhSachGhe(), TrangThaiGhe.TRONG);
        List<Ve> veTuDongCap = xetHangChoNoiBo(suat.getMaSuat());
        luuToanBo();
        return veTuDongCap;
    }

    public synchronized List<GiuGheTam> layDanhSachGiuGhe(String maSuat) {
        capNhatHetHanVaGhi();
        String ma = QuyDinhDatVe.chuanHoaMa(maSuat);
        return bangGiu.values().stream().filter(g -> g.getMaSuat().equals(ma))
                .sorted(Comparator.comparing(GiuGheTam::getHetHan)).toList();
    }

    public synchronized List<LuotCho> layDanhSachCho(String maSuat) {
        capNhatHetHanVaGhi();
        if (maSuat == null || maSuat.isBlank()) return List.of();
        return layHangChoNoiBo(QuyDinhDatVe.chuanHoaMa(maSuat)).toList();
    }

    public synchronized ThongKe.BaoCao thongKe(String maSuat) {
        capNhatHetHanVaGhi();
        SuatChieu suat = timSuatNoiBo(maSuat)
                .orElseThrow(() -> new RapPhimException("Không tìm thấy suất chiếu " + maSuat + "."));
        return ThongKe.tinh(suat, layHangChoNoiBo(suat.getMaSuat()).size());
    }

    public synchronized Path layThuMucDuLieu() { return khoDuLieu.getThuMucDuLieu(); }

    private Ve taoVe(SuatChieu suat, String tenKhach, String soDienThoai, List<String> maGhe) {
        Ve ve = new Ve(taoMa("VE-", soVeTiepTheo++), suat.getMaSuat(), tenKhach, soDienThoai, maGhe,
                LocalDateTime.now(dongHo));
        return ve;
    }

    private SuatChieu yeuCauSuatConHieuLuc(String maSuat) {
        SuatChieu suat = timSuatNoiBo(maSuat)
                .orElseThrow(() -> new RapPhimException("Không tìm thấy suất chiếu " + maSuat + "."));
        if (!suat.getThoiGianChieu().isAfter(LocalDateTime.now(dongHo))) {
            throw new RapPhimException("Suất chiếu đã bắt đầu hoặc đã kết thúc, không thể đặt thêm ghế.");
        }
        return suat;
    }

    private static void kiemTraSoGhe(int soGhe, SuatChieu suat) {
        if (soGhe < 1 || soGhe > suat.getSoDoGhe().getSoGheMoiHang()) {
            throw new IllegalArgumentException("Số ghế phải từ 1 đến " + suat.getSoDoGhe().getSoGheMoiHang()
                    + " (số ghế tối đa liền nhau trên một hàng).");
        }
    }

    private List<Ve> xetHangChoNoiBo(String maSuat) {
        HangDoi<LuotCho> hang = layHangChoNoiBo(maSuat);
        Optional<SuatChieu> timSuat = timSuatNoiBo(maSuat);
        if (hang.isEmpty() || timSuat.isEmpty()
                || !timSuat.get().getThoiGianChieu().isAfter(LocalDateTime.now(dongHo))) return List.of();
        SuatChieu suat = timSuat.get();
        List<Ve> daCap = new ArrayList<>();
        while (!hang.isEmpty()) {
            LuotCho dau = hang.peek();
            Optional<CumGhe> cum = suat.getSoDoGhe().timCumGheTrongGanTam(dau.getSoGhe());
            if (cum.isEmpty()) break; // Giữ đúng FIFO: yêu cầu sau không vượt yêu cầu đầu.
            hang.dequeue();
            Ve ve = taoVe(suat, dau.getTenKhach(), dau.getSoDienThoai(), cum.get().maGhe());
            suat.getSoDoGhe().datTrangThai(ve.getDanhSachGhe(), TrangThaiGhe.DA_DAT);
            bangVe.put(ve.getMaVe(), ve);
            daCap.add(ve);
        }
        return daCap;
    }

    private HangDoi<LuotCho> layHangChoNoiBo(String maSuat) {
        HangDoi<LuotCho> hang = hangChoTheoSuat.get(maSuat);
        if (hang == null) {
            hang = new HangDoi<>();
            hangChoTheoSuat.put(maSuat, hang);
        }
        return hang;
    }

    private Optional<SuatChieu> timSuatNoiBo(String maSuat) {
        if (maSuat == null || maSuat.isBlank()) return Optional.empty();
        String ma = maSuat.trim().toUpperCase(Locale.ROOT);
        return danhSachSuat.stream().filter(s -> s.getMaSuat().equals(ma)).findFirst();
    }

    private Optional<PhongChieu> timPhongNoiBo(String maPhong) {
        if (maPhong == null || maPhong.isBlank()) return Optional.empty();
        String ma = maPhong.trim().toUpperCase(Locale.ROOT);
        return danhSachPhong.stream().filter(p -> p.getMaPhong().equals(ma)).findFirst();
    }

    private static String taoMa(String tienTo, long so) {
        return tienTo + String.format(Locale.ROOT, "%06d", so);
    }

    private void napDuLieu() {
        for (List<String> dong : cacDongDuLieu(FILE_PHONG)) {
            try {
                PhongChieu phong = new PhongChieu(o(dong, 0), o(dong, 1), Integer.parseInt(o(dong, 2)), Integer.parseInt(o(dong, 3)));
                if (timPhongNoiBo(phong.getMaPhong()).isEmpty()) danhSachPhong.add(phong);
                else canhBao(FILE_PHONG, "Mã phòng trùng " + phong.getMaPhong());
            } catch (RuntimeException e) { canhBao(FILE_PHONG, e.getMessage()); }
        }
        for (List<String> dong : cacDongDuLieu(FILE_SUAT)) {
            try {
                PhongChieu phong = timPhongNoiBo(o(dong, 3)).orElseThrow(() -> new IllegalArgumentException("không tìm thấy phòng " + o(dong, 3)));
                SuatChieu suat = new SuatChieu(o(dong, 0), o(dong, 1), LocalDateTime.parse(o(dong, 2)), phong);
                if (timSuatNoiBo(suat.getMaSuat()).isPresent()) canhBao(FILE_SUAT, "Mã suất trùng " + suat.getMaSuat());
                else {
                    danhSachSuat.add(suat);
                    hangChoTheoSuat.put(suat.getMaSuat(), new HangDoi<>());
                }
            } catch (RuntimeException e) { canhBao(FILE_SUAT, e.getMessage()); }
        }
        for (List<String> dong : cacDongDuLieu(FILE_VE)) {
            try {
                SuatChieu suat = timSuatNoiBo(o(dong, 1)).orElseThrow(() -> new IllegalArgumentException("không tìm thấy suất " + o(dong, 1)));
                List<String> ghe = tachDanhSachGhe(o(dong, 4));
                kiemTraGheTrong(suat.getSoDoGhe(), ghe);
                Ve ve = new Ve(o(dong, 0), suat.getMaSuat(), o(dong, 2), o(dong, 3), ghe, LocalDateTime.parse(o(dong, 5)));
                if (bangVe.containsKey(ve.getMaVe())) throw new IllegalArgumentException("mã vé trùng " + ve.getMaVe());
                suat.getSoDoGhe().datTrangThai(ghe, TrangThaiGhe.DA_DAT);
                bangVe.put(ve.getMaVe(), ve);
                soVeTiepTheo = Math.max(soVeTiepTheo, soTiepTheo(ve.getMaVe(), "VE-"));
            } catch (RuntimeException e) { canhBao(FILE_VE, e.getMessage()); }
        }
        for (List<String> dong : cacDongDuLieu(FILE_HANG_CHO)) {
            try {
                String maSuat = QuyDinhDatVe.chuanHoaMa(o(dong, 1));
                if (timSuatNoiBo(maSuat).isEmpty()) throw new IllegalArgumentException("không tìm thấy suất " + maSuat);
                LuotCho luot = new LuotCho(o(dong, 0), maSuat, o(dong, 2), o(dong, 3),
                        Integer.parseInt(o(dong, 4)), LocalDateTime.parse(o(dong, 5)));
                if (luot.getSoGhe() > timSuatNoiBo(maSuat).orElseThrow().getSoDoGhe().getSoGheMoiHang()) {
                    throw new IllegalArgumentException("yêu cầu chờ vượt số ghế liền nhau tối đa");
                }
                layHangChoNoiBo(maSuat).enqueue(luot);
                soYeuCauTiepTheo = Math.max(soYeuCauTiepTheo, soTiepTheo(luot.getMaYeuCau(), "YC-"));
            } catch (RuntimeException e) { canhBao(FILE_HANG_CHO, e.getMessage()); }
        }
        for (List<String> dong : cacDongDuLieu(FILE_GIU)) {
            try {
                String maSuat = QuyDinhDatVe.chuanHoaMa(o(dong, 1));
                SuatChieu suat = timSuatNoiBo(maSuat).orElseThrow(() -> new IllegalArgumentException("không tìm thấy suất " + maSuat));
                List<String> ghe = tachDanhSachGhe(o(dong, 4));
                LocalDateTime batDau = LocalDateTime.parse(o(dong, 5));
                LocalDateTime hetHan = LocalDateTime.parse(o(dong, 6));
                GiuGheTam giu = new GiuGheTam(o(dong, 0), maSuat, o(dong, 2), o(dong, 3), ghe, batDau, hetHan);
                if (giu.daHetHan(LocalDateTime.now(dongHo))) continue;
                kiemTraGheTrong(suat.getSoDoGhe(), ghe);
                if (bangGiu.containsKey(giu.getMaGiu())) throw new IllegalArgumentException("mã giữ trùng " + giu.getMaGiu());
                suat.getSoDoGhe().datTrangThai(ghe, TrangThaiGhe.DANG_GIU);
                bangGiu.put(giu.getMaGiu(), giu);
                soGiuTiepTheo = Math.max(soGiuTiepTheo, soTiepTheo(giu.getMaGiu(), "GHE-"));
            } catch (RuntimeException e) { canhBao(FILE_GIU, e.getMessage()); }
        }
    }

    private void taoDuLieuMauNeuCan() {
        boolean vuaTaoDuLieu = capNhatPhimMauCuNeuCan();
        if (danhSachPhong.isEmpty()) {
            danhSachPhong.add(new PhongChieu("P01", "Phòng 1", 8, 12));
            danhSachPhong.add(new PhongChieu("P02", "Phòng 2", 10, 14));
            danhSachPhong.add(new PhongChieu("P03", "Phòng 3", 6, 10));
            vuaTaoDuLieu = true;
        }
        if (danhSachSuat.isEmpty()) {
            for (PhongChieu phong : danhSachPhong) {
                vuaTaoDuLieu |= !themBaSuatMauNoiBo(phong).isEmpty();
            }
        }
        if (vuaTaoDuLieu || !java.nio.file.Files.exists(khoDuLieu.getThuMucDuLieu().resolve(FILE_PHONG))) luuToanBo();
    }

    private boolean capNhatPhimMauCuNeuCan() {
        List<SuatChieu> lichMauCu = danhSachSuat.stream()
                .filter(suat -> suat.getMaSuat().matches("SC00[1-9]")
                        && PHIM_MAU_CU.contains(suat.getTenPhim()))
                .sorted(Comparator.comparing(SuatChieu::getThoiGianChieu)
                        .thenComparing(suat -> suat.getPhongChieu().getMaPhong()))
                .toList();
        for (SuatChieu suat : lichMauCu) {
            int khungGio = suat.getThoiGianChieu().getHour() < 12 ? 0
                    : suat.getThoiGianChieu().getHour() < 17 ? 1 : 2;
            suat.capNhatTenPhim(chonPhimMau(suat.getPhongChieu(), khungGio, suat.getThoiGianChieu()));
        }
        return !lichMauCu.isEmpty();
    }

    private List<SuatChieu> themBaSuatMauNoiBo(PhongChieu phong) {
        LocalDateTime hienTai = LocalDateTime.now(dongHo).withSecond(0).withNano(0);
        List<SuatChieu> daThem = new ArrayList<>();
        for (int i = 0; i < GIO_SUAT_MAU.size(); i++) {
            LocalDateTime gioChieu = hienTai.toLocalDate().atTime(GIO_SUAT_MAU.get(i));
            if (!gioChieu.isAfter(hienTai)) gioChieu = gioChieu.plusDays(1);
            LocalDateTime thoiDiemChieu = gioChieu;
            boolean daCoSuat = danhSachSuat.stream().anyMatch(suat ->
                    suat.getPhongChieu().getMaPhong().equals(phong.getMaPhong())
                            && suat.getThoiGianChieu().equals(thoiDiemChieu));
            if (daCoSuat) continue;

            String maSuat;
            do {
                maSuat = String.format(Locale.ROOT, "SC%03d", soSuatMauTiepTheo++);
            } while (timSuatNoiBo(maSuat).isPresent());
            SuatChieu suat = new SuatChieu(maSuat, chonPhimMau(phong, i, gioChieu), gioChieu, phong);
            danhSachSuat.add(suat);
            hangChoTheoSuat.put(maSuat, new HangDoi<>());
            daThem.add(suat);
        }
        return daThem;
    }

    private String chonPhimMau(PhongChieu phong, int viTriKhungGio, LocalDateTime gioChieu) {
        int soPhimUngVien = Math.min(PHIM_MAU.size(), danhSachPhong.size());
        int viTriPhong = Math.max(0, danhSachPhong.indexOf(phong));
        int viTriBatDau = (viTriPhong + viTriKhungGio) % soPhimUngVien;
        Set<String> phimDangChieuCungGio = new HashSet<>();
        for (SuatChieu suat : danhSachSuat) {
            if (suat.getThoiGianChieu().equals(gioChieu)) {
                phimDangChieuCungGio.add(suat.getTenPhim().toLowerCase(Locale.ROOT));
            }
        }
        for (int buoc = 0; buoc < soPhimUngVien; buoc++) {
            String phim = PHIM_MAU.get((viTriBatDau + buoc) % soPhimUngVien);
            if (!phimDangChieuCungGio.contains(phim.toLowerCase(Locale.ROOT))) return phim;
        }
        return PHIM_MAU.get(viTriBatDau) + " - " + phong.getMaPhong();
    }

    private void capNhatHetHanVaGhi() {
        if (xuLyHetHanNoiBo()) luuToanBo();
    }

    private boolean xuLyHetHanNoiBo() {
        LocalDateTime hienTai = LocalDateTime.now(dongHo);
        Set<String> cacSuatBiAnhHuong = new HashSet<>();
        boolean thayDoi = false;
        for (GiuGheTam giu : bangGiu.values()) {
            if (!giu.daHetHan(hienTai)) continue;
            bangGiu.remove(giu.getMaGiu());
            timSuatNoiBo(giu.getMaSuat()).ifPresent(suat -> {
                for (String maGhe : giu.getDanhSachGhe()) {
                    int[] toaDo = suat.getSoDoGhe().toaDoGhe(maGhe);
                    if (suat.getSoDoGhe().getTrangThai(toaDo[0], toaDo[1]) == TrangThaiGhe.DANG_GIU) {
                        suat.getSoDoGhe().datTrangThai(toaDo[0], toaDo[1], TrangThaiGhe.TRONG);
                    }
                }
            });
            cacSuatBiAnhHuong.add(giu.getMaSuat());
            thayDoi = true;
        }
        for (String maSuat : cacSuatBiAnhHuong) {
            List<Ve> veDuocCap = xetHangChoNoiBo(maSuat);
            if (!veDuocCap.isEmpty()) {
                thayDoi = true;
                for (Ve ve : veDuocCap) {
                    System.out.println("Giữ ghế hết hạn; tự động cấp vé cho khách đang chờ: " + ve);
                }
            }
        }
        return thayDoi;
    }

    private void xuLyHetHanNen() {
        synchronized (this) {
            if (daDong) return;
            try {
                capNhatHetHanVaGhi();
            } catch (RuntimeException e) {
                System.err.println("Không thể xử lý lượt giữ ghế hết hạn: " + e.getMessage());
            }
        }
    }

    private void luuToanBo() {
        List<List<String>> phong = danhSachPhong.stream().sorted(Comparator.comparing(PhongChieu::getMaPhong))
                .map(p -> List.of(p.getMaPhong(), p.getTenPhong(), Integer.toString(p.getSoHang()), Integer.toString(p.getSoGheMoiHang()))).toList();
        List<List<String>> suat = danhSachSuat.stream().sorted(Comparator.comparing(SuatChieu::getThoiGianChieu)
                        .thenComparing(SuatChieu::getMaSuat))
                .map(s -> List.of(s.getMaSuat(), s.getTenPhim(), s.getThoiGianChieu().toString(), s.getPhongChieu().getMaPhong())).toList();
        List<List<String>> ve = bangVe.values().stream().sorted(Comparator.comparing(Ve::getMaVe))
                .map(v -> List.of(v.getMaVe(), v.getMaSuat(), v.getTenKhach(), v.getSoDienThoai(),
                        String.join("|", v.getDanhSachGhe()), v.getThoiGianDat().toString())).toList();
        List<List<String>> cho = new ArrayList<>();
        for (SuatChieu s : danhSachSuat.stream().sorted(Comparator.comparing(SuatChieu::getMaSuat)).toList()) {
            for (LuotCho l : layHangChoNoiBo(s.getMaSuat())) {
                cho.add(List.of(l.getMaYeuCau(), l.getMaSuat(), l.getTenKhach(), l.getSoDienThoai(),
                        Integer.toString(l.getSoGhe()), l.getThoiGianDangKy().toString()));
            }
        }
        List<List<String>> giu = bangGiu.values().stream().sorted(Comparator.comparing(GiuGheTam::getMaGiu))
                .map(g -> List.of(g.getMaGiu(), g.getMaSuat(), g.getTenKhach(), g.getSoDienThoai(),
                        String.join("|", g.getDanhSachGhe()), g.getThoiGianBatDau().toString(), g.getHetHan().toString())).toList();
        khoDuLieu.ghiCsv(FILE_PHONG, COT_PHONG, phong);
        khoDuLieu.ghiCsv(FILE_SUAT, COT_SUAT, suat);
        khoDuLieu.ghiCsv(FILE_VE, COT_VE, ve);
        khoDuLieu.ghiCsv(FILE_HANG_CHO, COT_CHO, cho);
        khoDuLieu.ghiCsv(FILE_GIU, COT_GIU, giu);
    }

    private List<List<String>> cacDongDuLieu(String tenFile) {
        List<List<String>> tatCa = khoDuLieu.docCsv(tenFile);
        if (tatCa.size() <= 1) return List.of();
        return tatCa.subList(1, tatCa.size());
    }

    private static String o(List<String> dong, int viTri) {
        if (viTri >= dong.size()) throw new IllegalArgumentException("Thiếu cột " + (viTri + 1) + " trong CSV.");
        return dong.get(viTri).trim();
    }

    private static List<String> tachDanhSachGhe(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) throw new IllegalArgumentException("Danh sách ghế bị trống.");
        List<String> ketQua = new ArrayList<>();
        Set<String> daGap = new HashSet<>();
        for (String ma : chuoi.split("\\|")) {
            String ghe = ma.trim().toUpperCase(Locale.ROOT);
            if (ghe.isEmpty() || !daGap.add(ghe)) throw new IllegalArgumentException("Danh sách ghế rỗng hoặc bị trùng.");
            ketQua.add(ghe);
        }
        return ketQua;
    }

    private static void kiemTraGheTrong(SoDoGhe soDo, List<String> maGhe) {
        Set<String> daGap = new HashSet<>();
        List<String> maChuan = new ArrayList<>();
        for (String ma : maGhe) {
            int[] toaDo = soDo.toaDoGhe(ma);
            String chuan = SoDoGhe.tenGhe(toaDo[0], toaDo[1]);
            if (!daGap.add(chuan)) throw new IllegalArgumentException("Ghế bị lặp: " + chuan);
            if (soDo.getTrangThai(toaDo[0], toaDo[1]) != TrangThaiGhe.TRONG) {
                throw new IllegalArgumentException("Ghế " + chuan + " đã được đặt hoặc đang giữ.");
            }
            maChuan.add(chuan);
        }
        maGhe.clear();
        maGhe.addAll(maChuan);
    }

    private static long soTiepTheo(String ma, String tienTo) {
        if (ma == null || !ma.startsWith(tienTo)) return 1;
        try { return Long.parseLong(ma.substring(tienTo.length())) + 1; }
        catch (NumberFormatException e) { return 1; }
    }

    private static void canhBao(String tenFile, String noiDung) {
        System.err.println("Bỏ qua một dòng không hợp lệ trong " + tenFile + ": " + noiDung);
    }

    @Override
    public synchronized void close() {
        if (daDong) return;
        daDong = true;
        if (boDemHetHan != null) boDemHetHan.shutdownNow();
        luuToanBo();
    }
}
