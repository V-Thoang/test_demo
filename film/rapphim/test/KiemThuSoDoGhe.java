import mohinh.SoDoGhe;
import mohinh.TrangThaiGhe;
import mohinh.TrangThaiVe;
import ngoaile.HetGheException;
import ngoaile.RapPhimException;
import ngoaile.VeKhongHopLeException;

public class KiemThuSoDoGhe {

    public static void main(String[] args) {
        kiemTraEnumVaNgoaiLe();
        kiemTraMaHoaVaGiaiMaGhe();
        kiemTraDatGiuHuyGhe();
        kiemTraCuaSoTruotGanTamNhat();
        kiemTraDoiChieuVetCanNhieuTruongHop();
        System.out.println("PASS: Tat ca kiem thu SoDoGhe de    u dat.");
    }

    private static void kiemTraEnumVaNgoaiLe() {
        kiemTra(TrangThaiGhe.values().length == 3, "TrangThaiGhe phai co 3 gia tri");
        kiemTra(TrangThaiGhe.TRONG != null && TrangThaiGhe.DA_DAT != null && TrangThaiGhe.DANG_GIU != null,
                "TrangThaiGhe phai gom TRONG, DA_DAT, DANG_GIU");

        kiemTra(TrangThaiVe.values().length == 3, "TrangThaiVe phai co 3 gia tri");
        kiemTra(TrangThaiVe.DA_DAT != null && TrangThaiVe.DA_HUY != null && TrangThaiVe.DANG_GIU != null,
                "TrangThaiVe phai gom DA_DAT, DA_HUY, DANG_GIU");

        HetGheException ex1 = new HetGheException("het");
        VeKhongHopLeException ex2 = new VeKhongHopLeException("sai");
        kiemTra(ex1 instanceof RapPhimException, "HetGheException phai ke thua RapPhimException");
        kiemTra(ex2 instanceof RapPhimException, "VeKhongHopLeException phai ke thua RapPhimException");
        kiemTra((RuntimeException) ex1 != null, "RapPhimException phai ke thua RuntimeException");
    }

    private static void kiemTraMaHoaVaGiaiMaGhe() {
        kiemTra("A1".equals(SoDoGhe.taoMaGhe(0, 0)), "Ghe (0,0) phai la A1");
        kiemTra("C10".equals(SoDoGhe.taoMaGhe(2, 9)), "Ghe (2,9) phai la C10");
        int[] toaDo = SoDoGhe.giaiMaGhe("c10");
        kiemTra(toaDo[0] == 2 && toaDo[1] == 9, "Giai ma c10 phai ra (2,9)");
    }

    private static void kiemTraDatGiuHuyGhe() {
        SoDoGhe soDo = new SoDoGhe(4, 5);
        kiemTra(soDo.tongSoGhe() == 20, "Tong so ghe phai la 20");

        soDo.giuGhe(0, 0, "VE0001");
        kiemTra(soDo.layTrangThai(0, 0) == TrangThaiGhe.DANG_GIU, "Ghe (0,0) phai o trang thai DANG_GIU");
        kiemTra(soDo.demSoGheDangGiu() == 1, "demSoGheDangGiu phai la 1");

        // Xac nhan tu DANG_GIU sang DA_DAT cho cung ma ve
        soDo.datGhe(0, 0, "VE0001");
        kiemTra(soDo.layTrangThai(0, 0) == TrangThaiGhe.DA_DAT, "Ghe (0,0) phai chuyen sang DA_DAT");

        soDo.datGhe(1, 2, "VE0002");
        kiemTra(soDo.layTrangThai(1, 2) == TrangThaiGhe.DA_DAT, "Ghe (1,2) phai la DA_DAT");
        kiemTra("VE0002".equals(soDo.layMaVe(1, 2)), "Ma ve tai (1,2) phai la VE0002");

        boolean trungGhe = false;
        try {
            soDo.datGhe(1, 2, "VE0003");
        } catch (HetGheException ex) {
            trungGhe = true;
        }
        kiemTra(trungGhe, "Dat trung ghe phai nem HetGheException");

        boolean toaDoSai = false;
        try {
            soDo.layTrangThai(10, 0);
        } catch (VeKhongHopLeException ex) {
            toaDoSai = true;
        }
        kiemTra(toaDoSai, "Toa do ngoai pham vi phai nem VeKhongHopLeException");

        soDo.huyGhe(1, 2);
        kiemTra(soDo.gheTrong(1, 2), "Sau khi huy, ghe (1,2) phai TRONG");
    }

    private static void kiemTraCuaSoTruotGanTamNhat() {
        // Phong 5x7 -> tam phong (xp = 2.0, yp = 3.0)
        SoDoGhe soDo = new SoDoGhe(5, 7);

        // Khi trong hoan toan, k = 3 phai chon hang 2, cot 2..4 (yg = 3.0 => d^2 = 0.0)
        int[] tam = soDo.timNhomGheGanTamNhat(3);
        kiemTra(tam != null && tam[0] == 2 && tam[1] == 2, "Nhom 3 ghe giua phong 5x7 phai la (2,2)");
        kiemTra(Math.abs(soDo.tinhBinhPhuongKhoangCachTam(2, 2, 3) - 0.0) < 1e-9, "d^2 tai tam phai bang 0");

        // Chan ghe giua (2,3) -> hang 2 khong con 3 ghe lien tiep;
        // hang 1 va hang 3 cach tam d^2 = 1.0, hang 1 gap truoc se duoc chon tai (1, 2)
        soDo.datGhe(2, 3, "V_BLOCK");
        int[] ganNhi = soDo.timNhomGheGanTamNhat(3);
        kiemTra(ganNhi != null && ganNhi[0] == 1 && ganNhi[1] == 2, "Phai chon (1,2) khi (2,3) bi chan");
        kiemTra(Math.abs(soDo.tinhBinhPhuongKhoangCachTam(1, 2, 3) - 1.0) < 1e-9, "d^2 tai (1,2) phai bang 1.0");

        // Chan them bang DANG_GIU tai hang 1 va hang 3 -> phai lui ra hang 0 hoac hang 4 hoac canh
        soDo.giuGhe(1, 3, "V_HOLD");
        soDo.datGhe(3, 3, "V_BLOCK2");
        int[] kqSauChan = soDo.timNhomGheGanTamNhat(3);
        int[] vetCan = timVetCanGanTamNhat(soDo, 3);
        kiemTra(kqSauChan != null && vetCan != null
                && Math.abs(soDo.tinhBinhPhuongKhoangCachTam(kqSauChan[0], kqSauChan[1], 3)
                        - soDo.tinhBinhPhuongKhoangCachTam(vetCan[0], vetCan[1], 3)) < 1e-9,
                "Ket qua cua so truot phai dat d^2 toi uu nhu vet can");

        // Kiem tra truong hop khong du k ghe lien tiep
        SoDoGhe nho = new SoDoGhe(2, 4);
        nho.datGhe(0, 1, "A");
        nho.giuGhe(1, 2, "B");
        kiemTra(nho.timNhomGheGanTamNhat(3) == null, "Khong co 3 ghe lien ke phai tra ve null");
    }

    private static void kiemTraDoiChieuVetCanNhieuTruongHop() {
        SoDoGhe soDo = new SoDoGhe(6, 9);
        int[][] cacGheChan = {
                { 0, 4 }, { 1, 2 }, { 1, 6 }, { 2, 4 }, { 3, 3 }, { 3, 5 }, { 4, 1 }, { 4, 7 }, { 5, 4 }
        };
        for (int i = 0; i < cacGheChan.length; i++) {
            if (i % 2 == 0) {
                soDo.datGhe(cacGheChan[i][0], cacGheChan[i][1], "B" + i);
            } else {
                soDo.giuGhe(cacGheChan[i][0], cacGheChan[i][1], "H" + i);
            }
        }

        for (int k = 1; k <= 5; k++) {
            int[] cuaSo = soDo.timNhomGheGanTamNhat(k);
            int[] vetCan = timVetCanGanTamNhat(soDo, k);
            if (vetCan == null) {
                kiemTra(cuaSo == null, "Ca hai phai null khi k=" + k);
            } else {
                kiemTra(cuaSo != null, "Cua so truot khong duoc null khi k=" + k);
                kiemTra(cuaSo[0] == vetCan[0] && cuaSo[1] == vetCan[1],
                        "Cua so truot phai khop chinh xac vet can khi k=" + k);
            }
        }
    }

    private static int[] timVetCanGanTamNhat(SoDoGhe soDo, int k) {
        int[] totNhat = null;
        double minD2 = Double.MAX_VALUE;
        for (int h = 0; h < soDo.laySoHang(); h++) {
            for (int c = 0; c <= soDo.laySoCot() - k; c++) {
                boolean hopLe = true;
                for (int d = 0; d < k; d++) {
                    if (!soDo.gheTrong(h, c + d)) {
                        hopLe = false;
                        break;
                    }
                }
                if (hopLe) {
                    double d2 = soDo.tinhBinhPhuongKhoangCachTam(h, c, k);
                    if (d2 < minD2) {
                        minD2 = d2;
                        totNhat = new int[] { h, c };
                    }
                }
            }
        }
        return totNhat;
    }

    private static void kiemTra(boolean dieuKien, String thongBao) {
        assert dieuKien : thongBao;
        if (!dieuKien) {
            throw new AssertionError(thongBao);
        }
    }
}
