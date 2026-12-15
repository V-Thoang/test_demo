package thucnghiem;

import mohinh.CumGhe;
import mohinh.SoDoGhe;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Chạy riêng bằng `java thucnghiem.DoThoiGian` để tạo CSV so sánh hai thuật toán tìm ghế. */
public class DoThoiGian {
    private static final double TY_LE_GHE_DA_DAT = 0.35;
    private static final int SO_LAN_DO = 5;
    private static final int SO_LAN_LAM_NONG = 2;

    public static void main(String[] args) throws IOException {
        int[][] kichThuoc = {{30, 40}, {100, 120}, {250, 400}};
        int k = 8;
        List<String> dongCsv = new ArrayList<>();
        dongCsv.add("soHang,soGheMoiHang,k,tyLeDaDat,soLanDo,thuatToan,thoiGianTrungBinhNanosecond,ketQua");
        System.out.printf("%-12s %-20s %-24s%n", "Kích thước", "Duyệt từng đoạn", "Cửa sổ trượt");
        for (int i = 0; i < kichThuoc.length; i++) {
            int hang = kichThuoc[i][0];
            int cot = kichThuoc[i][1];
            SoDoGhe soDo = SinhDuLieu.taoSoDo(hang, cot, TY_LE_GHE_DA_DAT, 2025L + i);
            for (int lan = 0; lan < SO_LAN_LAM_NONG; lan++) {
                TimGheThuTungDoan.tim(soDo, k);
                soDo.timCumGheTrongGanTam(k);
            }
            long tongTuanTu = 0;
            long tongCuaSo = 0;
            Optional<CumGhe> ketQuaTuanTu = Optional.empty();
            Optional<CumGhe> ketQuaCuaSo = Optional.empty();
            for (int lan = 0; lan < SO_LAN_DO; lan++) {
                long batDau = System.nanoTime();
                ketQuaTuanTu = TimGheThuTungDoan.tim(soDo, k);
                tongTuanTu += System.nanoTime() - batDau;
                batDau = System.nanoTime();
                ketQuaCuaSo = soDo.timCumGheTrongGanTam(k);
                tongCuaSo += System.nanoTime() - batDau;
            }
            long thoiGianTuanTu = tongTuanTu / SO_LAN_DO;
            long thoiGianCuaSo = tongCuaSo / SO_LAN_DO;
            if (!ketQuaTuanTu.equals(ketQuaCuaSo)) {
                throw new IllegalStateException("Hai thuật toán trả về kết quả khác nhau ở sơ đồ " + hang + "x" + cot);
            }
            String ketQua = ketQuaCuaSo.map(c -> SoDoGhe.tenGhe(c.hang(), c.cotBatDau())).orElse("khong-co");
            dongCsv.add(hang + "," + cot + "," + k + "," + TY_LE_GHE_DA_DAT + "," + SO_LAN_DO + ",duyet_tung_doan," + thoiGianTuanTu + "," + ketQua);
            dongCsv.add(hang + "," + cot + "," + k + "," + TY_LE_GHE_DA_DAT + "," + SO_LAN_DO + ",cua_so_truot," + thoiGianCuaSo + "," + ketQua);
            System.out.printf("%-12s %-20d %-24d%n", hang + "x" + cot, thoiGianTuanTu, thoiGianCuaSo);
        }
        Path thuMucDocs = Files.isDirectory(Path.of("docs")) ? Path.of("docs") : Path.of("rapphim", "docs");
        Files.createDirectories(thuMucDocs);
        Path ketQua = thuMucDocs.resolve("ket_qua_do.csv");
        Files.write(ketQua, dongCsv, StandardCharsets.UTF_8);
        System.out.println("Đã ghi kết quả thực nghiệm vào " + ketQua.toAbsolutePath());
    }
}
