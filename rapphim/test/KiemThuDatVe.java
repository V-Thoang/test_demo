import dulieu_io.DocDuLieu;
import mohinh.GiuGheTam;
import mohinh.LuotCho;
import mohinh.SuatChieu;
import mohinh.TrangThaiGhe;
import mohinh.Ve;
import nghiepvu.QuanLyDatVe;
import ngoaile.HetGheException;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class KiemThuDatVe {
    static void chay() throws Exception {
        kiemTraDatVeHangChoVaLuuCsv();
        kiemTraCapNhatTenPhimMauCu();
        kiemTraGiuGheVaHetHan();
    }

    private static void kiemTraDatVeHangChoVaLuuCsv() throws Exception {
        Path thuMuc = KiemThuHoTro.taoThuMucTam("nghiepvu");
        DongHoGiaLap dongHo = new DongHoGiaLap(Instant.parse("2026-12-15T08:00:00Z"), ZoneId.of("UTC"));
        String maVeDuocCapTuDong;
        List<String> phimMau = List.of("Mẹ Mìn", "Con Mắt Thứ 3", "Trại Giam Hạnh Phúc");
        try {
            try (QuanLyDatVe quanLy = new QuanLyDatVe(new DocDuLieu(thuMuc), dongHo, false)) {
                for (String maPhong : List.of("P01", "P02", "P03")) {
                    List<SuatChieu> suatMau = quanLy.layDanhSachSuatChieu().stream()
                            .filter(suat -> suat.getPhongChieu().getMaPhong().equals(maPhong))
                            .toList();
                    KiemThuHoTro.bangNhau(suatMau.size(), 3,
                            "Mỗi phòng mẫu có đủ suất sáng, chiều, tối: " + maPhong);
                    KiemThuHoTro.bangNhau(suatMau.stream()
                                    .map(suat -> suat.getThoiGianChieu().getHour()).sorted().toList(),
                            List.of(9, 14, 19), "Khung giờ suất mẫu đúng cho phòng " + maPhong);
                    KiemThuHoTro.dung(suatMau.stream().allMatch(suat -> phimMau.contains(suat.getTenPhim())),
                            "Lịch mẫu chỉ sử dụng ba phim nhóm yêu cầu");
                }
                kiemTraKhongLapPhimCungGio(quanLy.layDanhSachSuatChieu());
                KiemThuHoTro.bangNhau(quanLy.themBaSuatMauChoPhong("P01").size(), 0,
                        "Không thêm trùng khi phòng đã có đủ suất mẫu");

                quanLy.themPhong("T01", "Phòng thử", 1, 4);
                List<SuatChieu> suatMoi = quanLy.themBaSuatMauChoPhong("T01");
                KiemThuHoTro.bangNhau(suatMoi.size(), 3,
                        "Có thể bổ sung ba khung giờ cho phòng đã tồn tại");
                KiemThuHoTro.bangNhau(suatMoi.stream()
                                .map(suat -> suat.getThoiGianChieu().getHour()).sorted().toList(),
                        List.of(9, 14, 19), "Phòng mới nhận đủ suất sáng, chiều, tối");
                kiemTraKhongLapPhimCungGio(quanLy.layDanhSachSuatChieu());
                LocalDateTime gioChieu = LocalDateTime.ofInstant(dongHo.instant(), dongHo.getZone()).plusHours(2);
                SuatChieu suat = quanLy.themSuatChieu("TSC", "Phim thử", gioChieu, "T01");
                Ve veDay = quanLy.datVe("TSC", "Khách đầu", "0900000001", 4);
                KiemThuHoTro.bangNhau(veDay.getDanhSachGhe(), List.of("A01", "A02", "A03", "A04"),
                        "Đặt đủ ghế liền nhau của phòng nhỏ");
                KiemThuHoTro.bangNhau(suat.getSoDoGhe().demTrangThai(TrangThaiGhe.DA_DAT), 4,
                        "Sơ đồ được cập nhật khi đặt vé");
                KiemThuHoTro.nemRa(HetGheException.class, () -> quanLy.datVe("TSC", "Khách khác", "", 1),
                        "Không đặt trùng khi đã hết ghế");
                SuatChieu suatCungPhong = quanLy.themSuatChieu("TSC2", "Suất tiếp theo", gioChieu.plusDays(1), "T01");
                quanLy.datVe("TSC2", "Khách suất tiếp theo", "", 1);
                KiemThuHoTro.bangNhau(suatCungPhong.getSoDoGhe().demTrangThai(TrangThaiGhe.DA_DAT), 1,
                        "Suất chiếu thứ hai có sơ đồ ghế riêng dù dùng cùng phòng");
                KiemThuHoTro.bangNhau(suat.getSoDoGhe().demTrangThai(TrangThaiGhe.DA_DAT), 4,
                        "Đặt ở suất thứ hai không đổi ghế của suất đầu");

                LuotCho dauHang = quanLy.dangKyCho("TSC", "Khách chờ 4", "0900000002", 4);
                LuotCho sauHang = quanLy.dangKyCho("TSC", "Khách chờ 1", "0900000003", 1);
                KiemThuHoTro.bangNhau(quanLy.layDanhSachCho("TSC"), List.of(dauHang, sauHang), "Yêu cầu được xếp theo FIFO");

                List<Ve> capTuDong = quanLy.huyVe(veDay.getMaVe());
                KiemThuHoTro.bangNhau(capTuDong.size(), 1, "Hủy vé tự động xét yêu cầu đầu hàng");
                KiemThuHoTro.bangNhau(capTuDong.get(0).getSoLuongGhe(), 4, "Yêu cầu đầu FIFO được cấp trước");
                KiemThuHoTro.bangNhau(quanLy.layDanhSachCho("TSC"), List.of(sauHang),
                        "Yêu cầu sau vẫn đợi khi yêu cầu đầu đã được xử lý");
                KiemThuHoTro.dung(quanLy.timVe(veDay.getMaVe()).isEmpty(), "Vé hủy bị xóa khỏi bảng băm vé");
                maVeDuocCapTuDong = capTuDong.get(0).getMaVe();
            }

            try (QuanLyDatVe quanLy = new QuanLyDatVe(new DocDuLieu(thuMuc), dongHo, false)) {
                KiemThuHoTro.bangNhau(quanLy.layDanhSachCho("TSC").size(), 1, "Hàng chờ còn lại được khôi phục từ CSV");
                KiemThuHoTro.dung(quanLy.timVe(maVeDuocCapTuDong).isPresent(), "Vé còn hiệu lực được khôi phục từ CSV");
                List<Ve> capVeTiep = quanLy.huyVe(maVeDuocCapTuDong);
                KiemThuHoTro.bangNhau(capVeTiep.size(), 1, "Hủy ghế xét yêu cầu tiếp theo trong hàng");
                KiemThuHoTro.bangNhau(capVeTiep.get(0).getTenKhach(), "Khách chờ 1", "FIFO cấp đúng khách chờ kế tiếp");
                KiemThuHoTro.dung(quanLy.layDanhSachCho("TSC").isEmpty(), "Hàng chờ rỗng sau khi cấp đủ ghế");
                KiemThuHoTro.bangNhau(quanLy.thongKe("TSC").soGheDaDat(), 1, "Thống kê số ghế đã đặt");
            }
        } finally {
            KiemThuHoTro.xoaThuMuc(thuMuc);
        }
    }

    private static void kiemTraKhongLapPhimCungGio(List<SuatChieu> danhSach) {
        for (int i = 0; i < danhSach.size(); i++) {
            for (int j = i + 1; j < danhSach.size(); j++) {
                SuatChieu a = danhSach.get(i);
                SuatChieu b = danhSach.get(j);
                if (a.getThoiGianChieu().equals(b.getThoiGianChieu())
                        && !a.getPhongChieu().getMaPhong().equals(b.getPhongChieu().getMaPhong())) {
                    KiemThuHoTro.dung(!a.getTenPhim().equalsIgnoreCase(b.getTenPhim()),
                            "Cùng một phim không được tạo ở nhiều phòng cùng thời điểm");
                }
            }
        }
    }

    private static void kiemTraCapNhatTenPhimMauCu() throws Exception {
        Path thuMuc = KiemThuHoTro.taoThuMucTam("doi-ten-phim-mau");
        DongHoGiaLap dongHo = new DongHoGiaLap(Instant.parse("2026-12-15T08:00:00Z"), ZoneId.of("UTC"));
        String maVe;
        DocDuLieu kho = new DocDuLieu(thuMuc);
        try {
            try (QuanLyDatVe quanLy = new QuanLyDatVe(kho, dongHo, false)) {
                maVe = quanLy.datVe("SC001", "Khách thử đổi phim", "", 1).getMaVe();
            }

            List<List<String>> lichCu = List.of(
                    List.of("SC001", "Hành trình bí ẩn", "2026-12-15T09:00", "P01"),
                    List.of("SC002", "Thành phố tương lai", "2026-12-15T14:00", "P01"),
                    List.of("SC003", "Khu rừng kỳ diệu", "2026-12-15T19:00", "P01"),
                    List.of("SC004", "Hành trình bí ẩn", "2026-12-15T09:00", "P02"),
                    List.of("SC005", "Thành phố tương lai", "2026-12-15T14:00", "P02"),
                    List.of("SC006", "Khu rừng kỳ diệu", "2026-12-15T19:00", "P02"),
                    List.of("SC007", "Hành trình bí ẩn", "2026-12-15T09:00", "P03"),
                    List.of("SC008", "Thành phố tương lai", "2026-12-15T14:00", "P03"),
                    List.of("SC009", "Khu rừng kỳ diệu", "2026-12-15T19:00", "P03"));
            kho.ghiCsv("suat.csv", List.of("maSuat", "tenPhim", "thoiGianChieu", "maPhong"), lichCu);

            try (QuanLyDatVe quanLy = new QuanLyDatVe(kho, dongHo, false)) {
                KiemThuHoTro.bangNhau(quanLy.timSuatChieu("SC001").orElseThrow().getTenPhim(), "Mẹ Mìn",
                        "Lịch mẫu cũ được cập nhật tên phim theo phòng");
                KiemThuHoTro.bangNhau(quanLy.timSuatChieu("SC004").orElseThrow().getTenPhim(), "Con Mắt Thứ 3",
                        "Phòng thứ hai nhận phim khác cùng giờ");
                KiemThuHoTro.bangNhau(quanLy.timSuatChieu("SC007").orElseThrow().getTenPhim(), "Trại Giam Hạnh Phúc",
                        "Phòng thứ ba nhận phim còn lại cùng giờ");
                KiemThuHoTro.dung(quanLy.timVe(maVe).isPresent(), "Đổi tên phim không làm mất vé đã đặt");
                KiemThuHoTro.bangNhau(quanLy.timSuatChieu("SC001").orElseThrow().getSoDoGhe()
                        .demTrangThai(TrangThaiGhe.DA_DAT), 1, "Đổi tên phim giữ nguyên trạng thái ghế đã đặt");
                kiemTraKhongLapPhimCungGio(quanLy.layDanhSachSuatChieu());
            }
        } finally {
            KiemThuHoTro.xoaThuMuc(thuMuc);
        }
    }

    private static void kiemTraGiuGheVaHetHan() throws Exception {
        Path thuMuc = KiemThuHoTro.taoThuMucTam("giu-ghe");
        DongHoGiaLap dongHo = new DongHoGiaLap(Instant.parse("2026-12-15T08:00:00Z"), ZoneId.of("UTC"));
        try {
            String maGiuConHan;
            try (QuanLyDatVe quanLy = new QuanLyDatVe(new DocDuLieu(thuMuc), dongHo, true)) {
                quanLy.themPhong("H01", "Phòng giữ", 1, 6);
                LocalDateTime gioChieu = LocalDateTime.ofInstant(dongHo.instant(), dongHo.getZone()).plusHours(2);
                SuatChieu suat = quanLy.themSuatChieu("HSC", "Phim giữ", gioChieu, "H01");
                GiuGheTam giuXacNhan = quanLy.giuGheTam("HSC", "Khách xác nhận", "", 2);
                KiemThuHoTro.bangNhau(giuXacNhan.getHetHan(), giuXacNhan.getThoiGianBatDau().plusMinutes(5),
                        "Thời hạn giữ đúng 5 phút");
                Ve ve = quanLy.xacNhanGiuGhe(giuXacNhan.getMaGiu());
                KiemThuHoTro.bangNhau(ve.getDanhSachGhe(), giuXacNhan.getDanhSachGhe(), "Xác nhận giữ tạo vé cùng ghế");
                KiemThuHoTro.bangNhau(suat.getSoDoGhe().demTrangThai(TrangThaiGhe.DA_DAT), 2,
                        "Xác nhận chuyển ghế giữ sang đã đặt");

                quanLy.datVe("HSC", "Khách mua tiếp", "", 2);
                GiuGheTam giuHetHan = quanLy.giuGheTam("HSC", "Khách hết hạn", "", 2);
                quanLy.dangKyCho("HSC", "Khách trong hàng", "", 1);
                dongHo.tienThoiGian(Duration.ofMinutes(5));
                doiDenKhiGheDuocGiaiPhong(quanLy, suat, giuHetHan.getDanhSachGhe());
                KiemThuHoTro.dung(quanLy.layDanhSachGiuGhe("HSC").stream().noneMatch(g -> g.getMaGiu().equals(giuHetHan.getMaGiu())),
                        "Lượt giữ bị gỡ ngay khi qua thời hạn");
                KiemThuHoTro.nemRa(HetGheException.class, () -> quanLy.xacNhanGiuGhe(giuHetHan.getMaGiu()),
                        "Không thể xác nhận lượt giữ đã hết hạn");
                KiemThuHoTro.bangNhau(quanLy.layDanhSachCho("HSC").size(), 0,
                        "Hàng chờ được tự động xét sau khi ghế hết hạn giữ");
                KiemThuHoTro.bangNhau(quanLy.layDanhSachVe().stream().filter(v -> v.getTenKhach().equals("Khách trong hàng")).count(), 1L,
                        "Khách trong hàng được cấp vé khi ghế giữ hết hạn");
                KiemThuHoTro.bangNhau(suat.getSoDoGhe().demTrangThai(TrangThaiGhe.DA_DAT), 5,
                        "Vé chờ được ghi vào sơ đồ sau khi tự động cấp");
                maGiuConHan = quanLy.giuGheTam("HSC", "Khách còn hạn", "", 1).getMaGiu();
            }

            try (QuanLyDatVe quanLy = new QuanLyDatVe(new DocDuLieu(thuMuc), dongHo, false)) {
                KiemThuHoTro.bangNhau(quanLy.layDanhSachGiuGhe("HSC").size(), 1,
                        "Lượt giữ còn hạn được lưu qua lần khởi động lại");
                KiemThuHoTro.bangNhau(quanLy.timSuatChieu("HSC").orElseThrow().getSoDoGhe()
                                .layMaGhe(TrangThaiGhe.DANG_GIU).size(), 1,
                        "Trạng thái ghế giữ được khôi phục từ CSV");
                KiemThuHoTro.dung(quanLy.xacNhanGiuGhe(maGiuConHan) != null, "Xác nhận lượt giữ còn hạn sau khi khởi động lại");
            }
        } finally {
            KiemThuHoTro.xoaThuMuc(thuMuc);
        }
    }

    private static void doiDenKhiGheDuocGiaiPhong(QuanLyDatVe quanLy, SuatChieu suat,
                                                   List<String> danhSachGhe) throws InterruptedException {
        long hetHanCho = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < hetHanCho) {
            synchronized (quanLy) {
                boolean daGiaiPhong = danhSachGhe.stream().allMatch(maGhe -> {
                    int[] toaDo = suat.getSoDoGhe().toaDoGhe(maGhe);
                    return suat.getSoDoGhe().getTrangThai(toaDo[0], toaDo[1]) != TrangThaiGhe.DANG_GIU;
                });
                if (daGiaiPhong) return;
            }
            Thread.sleep(50);
        }
        throw new AssertionError("Scheduler không giải phóng ghế giữ sau khi hết hạn.");
    }
}
