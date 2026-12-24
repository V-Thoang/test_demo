import mohinh.Ve;
import nghiepvu.QuanLyDatVe;
import ngoaile.RapPhimException;

import java.util.Scanner;

public class Menu {
    private final QuanLyDatVe ql;
    private final Scanner sc;

    public Menu(QuanLyDatVe ql) {
        this.ql = ql;
        this.sc = new Scanner(System.in);
    }

    public void chay() {
        while (true) {
            inMenu();
            String chon = sc.nextLine().trim();
            try {
                if (chon.equals("1")) {
                    xuLyXemSoDoGhe();
                } else if (chon.equals("2")) {
                    xuLyDatVe();
                } else if (chon.equals("3")) {
                    xuLyGiuHoacXacNhanGhe();
                } else if (chon.equals("4")) {
                    xuLyHuyVe();
                } else if (chon.equals("5")) {
                    xuLyTraCuuVe();
                } else if (chon.equals("6")) {
                    xuLyThongKe();
                } else if (chon.equals("0")) {
                    System.out.println("Cảm ơn bạn đã sử dụng hệ thống!");
                    break;
                } else {
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn từ 0 tới 6.");
                }
            } catch (RapPhimException e) {
                System.out.println("[LỖI NGHIỆP VỤ] " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("[LỖI NHẬP DỮ LIỆU] Vui lòng nhập số hợp lệ.");
            }
        }
    }

    private void inMenu() {
        System.out.println("\n===== HỆ THỐNG ĐẶT VÉ XEM PHIM =====");
        System.out.println("1. Xem sơ đồ ghế của suất chiếu");
        System.out.println("2. Đặt vé (1 ghế hoặc k ghế liền nhau)");
        System.out.println("3. Giữ ghế tạm thời (5 phút) / Xác nhận vé đang giữ");
        System.out.println("4. Hủy vé (tự động đặt cho hàng chờ)");
        System.out.println("5. Tra cứu vé theo mã vé");
        System.out.println("6. Thống kê tỉ lệ lấp đầy theo suất");
        System.out.println("0. Thoát");
        System.out.print("Chọn chức năng: ");
    }

    // 1. Xem sơ đồ suất chiếu
    private void xuLyXemSoDoGhe() {
        System.out.print("Nhập mã suất (vd SC01): ");
        String maSuat = sc.nextLine().trim().toUpperCase();
        System.out.println(ql.laySoDoGheChuoi(maSuat));
    }

    // 2. Gộp đặt 1 ghế & k ghế: đề xuất cụm gần tâm -> xác nhận / đặt thủ công / hủy
    private void xuLyDatVe() {
        System.out.print("Nhập mã suất (vd SC01): ");
        String maSuat = sc.nextLine().trim().toUpperCase();
        System.out.print("Nhập tên khách hàng: ");
        String ten = sc.nextLine().trim();
        System.out.print("Nhập số điện thoại: ");
        String sdt = sc.nextLine().trim();
        System.out.print("Nhập số lượng ghế cần đặt (k >= 1): ");
        int k = Integer.parseInt(sc.nextLine().trim());

        String[] deXuat = ql.deXuatCumGhe(maSuat, k);
        if (deXuat != null) {
            System.out.print("Đề xuất " + k + " ghế gần trung tâm nhất: ");
            System.out.println(String.join(", ", deXuat));
            System.out.println("  1. Xác nhận đặt các ghế đề xuất");
            System.out.println("  2. Đặt thủ công (chọn mã ghế khác)");
            System.out.println("  3. Hủy đặt vé");
            System.out.print("Chọn (1/2/3): ");
            String luaChon = sc.nextLine().trim();

            if (luaChon.equals("1")) {
                for (String maGhe : deXuat) {
                    System.out.println(ql.datGheHoacCho(maSuat, ten, sdt, maGhe));
                }
            } else if (luaChon.equals("2")) {
                datThuCong(maSuat, ten, sdt);
            } else {
                System.out.println("Đã hủy thao tác đặt vé.");
            }
        } else {
            System.out.println("Hiện không còn cụm " + k + " ghế trống liền nhau.");
            System.out.println("  1. Đặt thủ công (ghế đang giữ/đã đặt sẽ vào hàng chờ tự động)");
            System.out.println("  2. Hủy đặt vé");
            System.out.print("Chọn (1/2): ");
            String luaChon = sc.nextLine().trim();

            if (luaChon.equals("1")) {
                datThuCong(maSuat, ten, sdt);
            } else {
                System.out.println("Đã hủy thao tác đặt vé.");
            }
        }
    }

    private void datThuCong(String maSuat, String ten, String sdt) {
        System.out.println(ql.laySoDoGheChuoi(maSuat));
        System.out.print("Nhập mã ghế muốn đặt (vd C4 hoặc C4, C5): ");
        String[] dsGhe = sc.nextLine().trim().toUpperCase().split(",");
        for (String g : dsGhe) {
            String maGhe = g.trim();
            if (maGhe.isEmpty()) continue;
            System.out.println(ql.datGheHoacCho(maSuat, ten, sdt, maGhe));
        }
    }

    // 3. Giữ ghế tạm thời và xác nhận ghế đang giữ
    private void xuLyGiuHoacXacNhanGhe() {
        System.out.println("  a. Giữ ghế tạm thời (5 phút)");
        System.out.println("  b. Xác nhận thanh toán vé đang giữ");
        System.out.print("Chọn (a/b): ");
        String sub = sc.nextLine().trim().toLowerCase();

        if (sub.equals("a")) {
            System.out.print("Nhập mã suất (vd SC01): ");
            String maSuat = sc.nextLine().trim().toUpperCase();
            System.out.println(ql.laySoDoGheChuoi(maSuat));
            System.out.print("Nhập tên khách hàng: ");
            String ten = sc.nextLine().trim();
            System.out.print("Nhập số điện thoại: ");
            String sdt = sc.nextLine().trim();
            System.out.print("Nhập mã ghế muốn giữ (vd D5 hoặc F1, F2, F3): ");
            String[] dsGhe = sc.nextLine().trim().toUpperCase().split(",");

            for (String ghe : dsGhe) {
                String maGhe = ghe.trim();
                if (maGhe.isEmpty()) continue;
                try {
                    Ve ve = ql.giuGheTam(maSuat, ten, sdt, maGhe);
                    System.out.println("Đã giữ ghế " + maGhe + " trong 5 phút! Mã vé: " + ve.getMaVe() + " | " + ve);
                } catch (Exception e) {
                    System.out.println("Không giữ được ghế " + maGhe + ": " + e.getMessage());
                }
            }
        } else if (sub.equals("b")) {
            System.out.print("Nhập mã vé đang giữ (vd VE0020 hoặc VE0020, VE0021): ");
            String[] dsMaVe = sc.nextLine().trim().toUpperCase().split(",");
            for (String mv : dsMaVe) {
                String maVe = mv.trim();
                if (maVe.isEmpty()) continue;
                try {
                    System.out.println(ql.xacNhanVe(maVe));
                } catch (RapPhimException e) {
                    System.out.println("[LỖI NGHIỆP VỤ - " + maVe + "] " + e.getMessage());
                }
            }
        } else {
            System.out.println("Lựa chọn không hợp lệ!");
        }
    }

    // 4. Hủy vé suất chiếu
    private void xuLyHuyVe() {
        System.out.print("Nhập mã vé cần hủy (vd VE0001 hoặc VE0001, VE0002): ");
        String[] dsMaVe = sc.nextLine().trim().toUpperCase().split(",");
        for (String mv : dsMaVe) {
            String maVe = mv.trim();
            if (maVe.isEmpty()) continue;
            try {
                System.out.println(ql.huyVe(maVe));
            } catch (RapPhimException e) {
                System.out.println("[LỖI NGHIỆP VỤ - " + maVe + "] " + e.getMessage());
            }
        }
    }

    // 5. Tra cứu vé suất chiếu
    private void xuLyTraCuuVe() {
        System.out.print("Nhập mã vé cần tra cứu (vd VE0001 hoặc VE0001, VE0002): ");
        String[] dsMaVe = sc.nextLine().trim().toUpperCase().split(",");
        for (String mv : dsMaVe) {
            String maVe = mv.trim();
            if (maVe.isEmpty()) continue;
            Ve ve = ql.timVe(maVe);
            if (ve == null) {
                System.out.println("Không tìm thấy vé: " + maVe);
            } else {
                System.out.println("Thông tin vé: " + ve);
            }
        }
    }

    // 6. Thống kê tỉ lệ suất chiếu
    private void xuLyThongKe() {
        System.out.print("Nhập mã suất cần thống kê (vd SC01): ");
        String maSuat = sc.nextLine().trim().toUpperCase();
        System.out.println(ql.thongKeTiLeLapDay(maSuat));
        System.out.println(ql.laySoDoGheChuoi(maSuat));
    }
}