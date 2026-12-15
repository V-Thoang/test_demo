import dulieu_io.DocDuLieu;
import java.nio.file.Path;
import java.util.List;

public class KiemThuDocDuLieu {
    static void chay() throws Exception {
        Path thuMuc = KiemThuHoTro.taoThuMucTam("csv");
        try {
            DocDuLieu doc = new DocDuLieu(thuMuc);
            List<String> header = List.of("ten", "ghiChu", "nhieuDong");
            List<List<String>> duLieu = List.of(List.of("Phim, phần hai", "Nói \"xin chào\"", "dòng 1\ndòng 2"));
            doc.ghiCsv("kiemtra.csv", header, duLieu);
            KiemThuHoTro.bangNhau(doc.docCsv("kiemtra.csv"), List.of(header, duLieu.get(0)),
                    "CSV giữ dấu phẩy, ngoặc kép và xuống dòng trong trường");
            KiemThuHoTro.bangNhau(doc.docCsv("khong-ton-tai.csv"), List.of(), "File chưa có trả danh sách rỗng");
            KiemThuHoTro.nemRa(IllegalArgumentException.class, () -> doc.docCsv("..\\ngoai.csv"),
                    "Chặn tên file vượt thư mục dữ liệu");
        } finally {
            KiemThuHoTro.xoaThuMuc(thuMuc);
        }
    }
}
