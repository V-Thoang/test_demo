package giaodien;

import mohinh.SoDoGhe;
import mohinh.SuatChieu;

public final class HienThiSoDo {
    private HienThiSoDo() { }

    public static void hienThi(SuatChieu suat) {
        SoDoGhe soDo = suat.getSoDoGhe();
        System.out.println("\nMàn chiếu: " + suat.getTenPhim() + " | " + suat.getMaSuat()
                + " | " + suat.getPhongChieu().getTenPhong());
        System.out.println("                    MÀN CHIẾU");
        System.out.println("          --------------------------------");
        System.out.print("     ");
        for (int cot = 0; cot < soDo.getSoGheMoiHang(); cot++) {
            System.out.printf(java.util.Locale.ROOT, " %3d", cot + 1);
        }
        System.out.println();
        for (int hang = 0; hang < soDo.getSoHang(); hang++) {
            System.out.printf("%4s ", SoDoGhe.tenHang(hang));
            for (int cot = 0; cot < soDo.getSoGheMoiHang(); cot++) {
                System.out.print(" " + soDo.getTrangThai(hang, cot).getKyHieu());
            }
            System.out.println();
        }
        System.out.println("[ ] Trống    [X] Đã đặt    [G] Đang giữ tạm");
    }
}
