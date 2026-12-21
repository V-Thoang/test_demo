import cautruc.BangBam;
import dulieu_io.DocDuLieu;
import mohinh.PhongChieu;
import mohinh.SuatChieu;
import mohinh.Ve;
import nghiepvu.QuanLyDatVe;


import java.io.IOException;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        try {
            String thuMuc = "film/rapphim/dulieu/";

            BangBam<String, PhongChieu> bangPhong = DocDuLieu.docPhong(thuMuc + "phong.csv");
            BangBam<String, SuatChieu> bangSuat = DocDuLieu.docSuat(thuMuc + "suat.csv", bangPhong);
            BangBam<String, Ve> bangVe = DocDuLieu.docVe(thuMuc + "ve.csv", bangSuat);
            DocDuLieu.docHangCho(thuMuc + "hangcho.csv", bangSuat);

            System.out.println("Nạp dữ liệu thành công! Phòng: " + bangPhong.size()
                    + " | Suất: " + bangSuat.size()
                    + " | Vé: " + bangVe.size());

            QuanLyDatVe ql = new QuanLyDatVe(bangSuat, bangVe);
            Menu menu = new Menu(ql);
            menu.chay();
        } catch (IOException e) {
            System.out.println("Lỗi đọc file dữ liệu: " + e.getMessage());
        }
    }
}