import dulieu_io.DocDuLieu;
import giaodien.Menu;
import nghiepvu.QuanLyDatVe;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (QuanLyDatVe quanLy = new QuanLyDatVe(new DocDuLieu());
             Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new Menu(quanLy, scanner).chay();
        } catch (RuntimeException e) {
            System.err.println("Không thể khởi động hệ thống: " + e.getMessage());
        }
    }
}
