package giaodien;

import mohinh.GiuGheTam;
import mohinh.LuotCho;
import mohinh.PhongChieu;
import mohinh.SuatChieu;
import mohinh.Ve;
import nghiepvu.QuanLyDatVe;
import nghiepvu.ThongKe;
import ngoaile.HetGheException;
import ngoaile.RapPhimException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Giao diện dòng lệnh để sinh viên dễ chạy và theo dõi các cấu trúc dữ liệu. */
public class Menu {
    private static final DateTimeFormatter DINH_DANG_NGAY_GIO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final QuanLyDatVe quanLy;
    private final Scanner scanner;

    public Menu(QuanLyDatVe quanLy, Scanner scanner) {
        this.quanLy = java.util.Objects.requireNonNull(quanLy, "Bộ quản lý không được null.");
        this.scanner = java.util.Objects.requireNonNull(scanner, "Scanner không được null.");
    }

    public void chay() {
        System.out.println("===============================================");
        System.out.println("       HỆ THỐNG ĐẶT VÉ XEM PHIM (CONSOLE)");
        System.out.println("===============================================");
        System.out.println("Dữ liệu được lưu tại: " + quanLy.layThuMucDuLieu());
        while (true) {
            if (!scanner.hasNextLine()) {
                System.out.println("Đã kết thúc dữ liệu nhập. Hệ thống sẽ lưu và thoát.");
                return;
            }
            inMenu();
            int luaChon = docSoNguyen("Chọn chức năng: ", 0, 14);
            try {
                switch (luaChon) {
                    case 0 -> { System.out.println("Đã lưu dữ liệu. Tạm biệt!"); return; }
                    case 1 -> inDanhSachPhong();
                    case 2 -> inDanhSachSuat();
                    case 3 -> xemSoDoGhe();
                    case 4 -> datVe();
                    case 5 -> huyVe();
                    case 6 -> traCuuVe();
                    case 7 -> dangKyCho();
                    case 8 -> xemDanhSachCho();
                    case 9 -> giuGheTam();
                    case 10 -> xacNhanGiuGhe();
                    case 11 -> huyGiuGhe();
                    case 12 -> xemThongKe();
                    case 13 -> xemDanhSachVe();
                    case 14 -> themPhongVaSuat();
                    default -> System.out.println("Chức năng không hợp lệ.");
                }
            } catch (RapPhimException | IllegalArgumentException e) {
                System.out.println("Không thực hiện được: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Đã xảy ra lỗi: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void inMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Xem danh sách phòng chiếu");
        System.out.println("2. Xem danh sách suất chiếu");
        System.out.println("3. Xem sơ đồ ghế");
        System.out.println("4. Đặt vé (tự chọn cụm ghế gần tâm)");
        System.out.println("5. Hủy vé");
        System.out.println("6. Tra cứu vé");
        System.out.println("7. Đăng ký danh sách chờ");
        System.out.println("8. Xem danh sách chờ");
        System.out.println("9. Giữ ghế tạm 5 phút");
        System.out.println("10. Xác nhận lượt giữ ghế");
        System.out.println("11. Hủy lượt giữ ghế");
        System.out.println("12. Thống kê suất chiếu");
        System.out.println("13. Xem danh sách vé còn hiệu lực");
        System.out.println("14. Thêm phòng và suất chiếu");
        System.out.println("0. Lưu và thoát");
    }

    private void inDanhSachPhong() {
        List<PhongChieu> phong = quanLy.layDanhSachPhong();
        System.out.println("\nDANH SÁCH PHÒNG");
        if (phong.isEmpty()) System.out.println("Chưa có phòng chiếu.");
        for (PhongChieu p : phong) System.out.println("- " + p);
    }

    private void inDanhSachSuat() {
        List<SuatChieu> suat = quanLy.layDanhSachSuatChieu();
        System.out.println("\nDANH SÁCH SUẤT CHIẾU");
        if (suat.isEmpty()) System.out.println("Chưa có suất chiếu.");
        for (SuatChieu s : suat) {
            System.out.println("- " + s + " | trống " + s.getSoDoGhe().demTrangThai(mohinh.TrangThaiGhe.TRONG)
                    + "/" + s.getSoDoGhe().getTongSoGhe());
        }
    }

    private Optional<SuatChieu> chonSuat() {
        inDanhSachSuat();
        String maSuat = docChuoi("Nhập mã suất chiếu: ");
        Optional<SuatChieu> suat = quanLy.timSuatChieu(maSuat);
        if (suat.isEmpty()) System.out.println("Không tìm thấy suất chiếu " + maSuat + ".");
        return suat;
    }

    private void xemSoDoGhe() {
        chonSuat().ifPresent(HienThiSoDo::hienThi);
    }

    private void datVe() {
        Optional<SuatChieu> luaChon = chonSuat();
        if (luaChon.isEmpty()) return;
        SuatChieu suat = luaChon.get();
        String ten = docChuoi("Tên khách hàng: ");
        String dienThoai = docChuoi("Số điện thoại (có thể bỏ trống): ");
        int soGhe = docSoNguyen("Số ghế ngồi liền nhau: ", 1, suat.getSoDoGhe().getSoGheMoiHang());
        try {
            Ve ve = quanLy.datVe(suat.getMaSuat(), ten, dienThoai, soGhe);
            System.out.println("Đặt vé thành công: " + ve);
        } catch (HetGheException e) {
            System.out.println(e.getMessage());
            if (xacNhan("Bạn có muốn đăng ký vào danh sách chờ không? (y/n): ")) {
                LuotCho luot = quanLy.dangKyCho(suat.getMaSuat(), ten, dienThoai, soGhe);
                System.out.println("Đã thêm vào cuối hàng đợi: " + luot.getMaYeuCau());
            }
        }
    }

    private void huyVe() {
        String maVe = docChuoi("Mã vé cần hủy: ");
        List<Ve> tuDongCap = quanLy.huyVe(maVe);
        System.out.println("Đã hủy vé và giải phóng ghế.");
        inVeTuDongCap(tuDongCap);
    }

    private void traCuuVe() {
        String maVe = docChuoi("Mã vé cần tra cứu: ");
        Optional<Ve> ve = quanLy.timVe(maVe);
        if (ve.isPresent()) System.out.println(ve.get());
        else System.out.println("Không tìm thấy vé còn hiệu lực có mã " + maVe + ".");
    }

    private void xemDanhSachVe() {
        List<Ve> danhSach = quanLy.layDanhSachVe();
        System.out.println("\nDANH SÁCH VÉ CÒN HIỆU LỰC");
        if (danhSach.isEmpty()) System.out.println("Chưa có vé nào.");
        for (Ve ve : danhSach) System.out.println("- " + ve);
    }

    private void dangKyCho() {
        Optional<SuatChieu> luaChon = chonSuat();
        if (luaChon.isEmpty()) return;
        SuatChieu suat = luaChon.get();
        String ten = docChuoi("Tên khách hàng: ");
        String dienThoai = docChuoi("Số điện thoại (có thể bỏ trống): ");
        int soGhe = docSoNguyen("Số ghế liền nhau muốn chờ: ", 1, suat.getSoDoGhe().getSoGheMoiHang());
        LuotCho luot = quanLy.dangKyCho(suat.getMaSuat(), ten, dienThoai, soGhe);
        System.out.println("Đã đăng ký: " + luot);
    }

    private void xemDanhSachCho() {
        Optional<SuatChieu> luaChon = chonSuat();
        if (luaChon.isEmpty()) return;
        List<LuotCho> hang = quanLy.layDanhSachCho(luaChon.get().getMaSuat());
        System.out.println("\nDANH SÁCH CHỜ FIFO");
        if (hang.isEmpty()) System.out.println("Chưa có khách trong hàng đợi.");
        for (int i = 0; i < hang.size(); i++) System.out.println((i + 1) + ". " + hang.get(i));
    }

    private void giuGheTam() {
        Optional<SuatChieu> luaChon = chonSuat();
        if (luaChon.isEmpty()) return;
        SuatChieu suat = luaChon.get();
        String ten = docChuoi("Tên khách hàng: ");
        String dienThoai = docChuoi("Số điện thoại (có thể bỏ trống): ");
        int soGhe = docSoNguyen("Số ghế liền nhau muốn giữ: ", 1, suat.getSoDoGhe().getSoGheMoiHang());
        GiuGheTam giu = quanLy.giuGheTam(suat.getMaSuat(), ten, dienThoai, soGhe);
        System.out.println("Đã giữ ghế: " + giu);
        System.out.println("Nhập mã giữ ở mục 10 để xác nhận trước thời điểm hết hạn.");
    }

    private void xacNhanGiuGhe() {
        String maGiu = docChuoi("Mã giữ ghế: ");
        Ve ve = quanLy.xacNhanGiuGhe(maGiu);
        System.out.println("Đã xác nhận giữ ghế thành vé: " + ve);
    }

    private void huyGiuGhe() {
        String maGiu = docChuoi("Mã giữ ghế cần hủy: ");
        List<Ve> tuDongCap = quanLy.huyGiuGhe(maGiu);
        System.out.println("Đã hủy lượt giữ ghế.");
        inVeTuDongCap(tuDongCap);
    }

    private void xemThongKe() {
        Optional<SuatChieu> luaChon = chonSuat();
        if (luaChon.isEmpty()) return;
        SuatChieu suat = luaChon.get();
        ThongKe.BaoCao baoCao = quanLy.thongKe(suat.getMaSuat());
        System.out.printf(java.util.Locale.ROOT,
                "Tổng ghế: %d | Đã đặt: %d | Đang giữ: %d | Còn trống: %d | Hàng chờ: %d | Lấp đầy: %.2f%%%n",
                baoCao.tongSoGhe(), baoCao.soGheDaDat(), baoCao.soGheDangGiu(), baoCao.soGheTrong(),
                baoCao.soYeuCauCho(), baoCao.tyLeLapDay());
    }

    private void themPhongVaSuat() {
        System.out.println("\n1. Thêm phòng");
        System.out.println("2. Thêm suất chiếu");
        System.out.println("3. Bổ sung các suất sáng, chiều, tối cho phòng");
        int luaChon = docSoNguyen("Chọn: ", 1, 3);
        if (luaChon == 1) {
            String ma = docChuoi("Mã phòng: ");
            String ten = docChuoi("Tên phòng: ");
            int soHang = docSoNguyen("Số hàng: ", 1, 100);
            int soGhe = docSoNguyen("Số ghế mỗi hàng: ", 1, 200);
            quanLy.themPhong(ma, ten, soHang, soGhe);
            System.out.println("Đã thêm phòng " + ma + ".");
        } else if (luaChon == 2) {
            inDanhSachPhong();
            String ma = docChuoi("Mã suất chiếu mới: ");
            String tenPhim = docChuoi("Tên phim: ");
            LocalDateTime gio = docNgayGio("Thời gian chiếu (yyyy-MM-dd HH:mm): ");
            String maPhong = docChuoi("Mã phòng: ");
            SuatChieu suat = quanLy.themSuatChieu(ma, tenPhim, gio, maPhong);
            System.out.println("Đã thêm suất chiếu: " + suat);
        } else {
            inDanhSachPhong();
            String maPhong = docChuoi("Mã phòng cần bổ sung suất: ");
            List<SuatChieu> daThem = quanLy.themBaSuatMauChoPhong(maPhong);
            if (daThem.isEmpty()) {
                System.out.println("Phòng đã có đủ các suất mẫu sắp tới hoặc không còn suất nào trống thời gian.");
            } else {
                System.out.println("Đã bổ sung " + daThem.size() + " suất chiếu:");
                for (SuatChieu suat : daThem) System.out.println("- " + suat);
            }
        }
    }

    private LocalDateTime docNgayGio(String loiNhac) {
        while (true) {
            String chuoi = docChuoi(loiNhac);
            try { return LocalDateTime.parse(chuoi, DINH_DANG_NGAY_GIO); }
            catch (DateTimeParseException e) { System.out.println("Ngày giờ không đúng định dạng. Ví dụ: 2026-12-20 19:30"); }
        }
    }

    private void inVeTuDongCap(List<Ve> danhSach) {
        if (danhSach.isEmpty()) {
            System.out.println("Không có vé chờ nào được cấp tự động trong lượt này.");
        } else {
            System.out.println("Hệ thống tự động cấp vé cho khách đang chờ:");
            for (Ve ve : danhSach) System.out.println("- " + ve);
        }
    }

    private String docChuoi(String loiNhac) {
        System.out.print(loiNhac);
        if (!scanner.hasNextLine()) throw new IllegalStateException("Đã hết dữ liệu nhập.");
        return scanner.nextLine().trim();
    }

    private int docSoNguyen(String loiNhac, int min, int max) {
        while (true) {
            String chuoi = docChuoi(loiNhac);
            try {
                int so = Integer.parseInt(chuoi);
                if (so >= min && so <= max) return so;
            } catch (NumberFormatException ignored) { }
            System.out.println("Vui lòng nhập số nguyên từ " + min + " đến " + max + ".");
        }
    }

    private boolean xacNhan(String loiNhac) {
        while (true) {
            String traLoi = docChuoi(loiNhac);
            if (traLoi.equalsIgnoreCase("y") || traLoi.equalsIgnoreCase("c") || traLoi.equalsIgnoreCase("co")) return true;
            if (traLoi.equalsIgnoreCase("n") || traLoi.equalsIgnoreCase("k") || traLoi.equalsIgnoreCase("khong")) return false;
            System.out.println("Vui lòng nhập y hoặc n.");
        }
    }
}
