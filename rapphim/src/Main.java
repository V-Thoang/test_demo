import cautruc.BangBam;
import dulieu_io.DocDuLieu;
import mohinh.PhongChieu;
import mohinh.SuatChieu;
import mohinh.Ve;
import nghiepvu.QuanLyDatVe;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        try {
            BangBam<String, PhongChieu> bangPhong = DocDuLieu.docPhong("rapphim/dulieu/phong.csv");
            BangBam<String, SuatChieu> bangSuat = DocDuLieu.docSuat("rapphim/dulieu/suat.csv", bangPhong);
            BangBam<String, Ve> bangVe = DocDuLieu.docVe("rapphim/dulieu/ve.csv", bangSuat);

            System.out.println("Nạp dữ liệu thành công! Phòng: " + bangPhong.size()
                    + " | Suất: " + bangSuat.size()
                    + " | Vé: " + bangVe.size());

            QuanLyDatVe ql = new QuanLyDatVe(bangSuat, bangVe);
            docHangChoTheoGhe("rapphim/dulieu/hangcho.csv", ql);
            Menu menu = new Menu(ql);
            menu.chay();
        } catch (IOException e) {
            System.out.println("Lỗi đọc file dữ liệu: " + e.getMessage());
        }
    }

    private static void docHangChoTheoGhe(String duongDan, QuanLyDatVe ql) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(duongDan))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] cot = line.split(",");
                if (cot.length >= 4) {
                    ql.themVaoHangChoMau(cot[0].trim(), cot[1].trim(), cot[2].trim(), cot[3].trim());
                }
            }
        }
    }
}