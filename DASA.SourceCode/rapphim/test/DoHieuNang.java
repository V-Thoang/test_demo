import cautruc.BangBam;
import cautruc.HangDoi;
import mohinh.SoDoGhe;
import mohinh.TrangThaiGhe;
import mohinh.TrangThaiVe;
import mohinh.Ve;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;

/**
 * Chuong trinh do hieu nang thuc te (lay trung vi 5 luot do):
 *  1. BangBam<K, V> (O(1) trung binh)   vs  Tim kiem tuyen tinh (O(N))
 *  2. Cua so truot  (O(m * n))          vs  Vet can 3 vong lap (O(m * n * k))
 *  3. HangDoi mang vong (O(1) khau hao) vs  Hang doi mang thuong (poll O(N))
 */
public class DoHieuNang {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        System.out.println("==============================================================================================");
        System.out.println("                       DO HIEU NANG THUC TE - HE THONG RAP PHIM                               ");
        System.out.println("==============================================================================================");

        doTraCuuVe();
        doTimGheGanTam();
        doHangDoiFIFO();

        System.out.println("\n==============================================================================================");
        System.out.println("                                    HOAN TAT DO HIEU NANG!                                    ");
        System.out.println("==============================================================================================");
    }

    /**
     * Ham phu: lay trung vi (median) tu mang thoi gian de loai bo nhieu GC / Windows
     */
    private static double tinhTrungVi(double[] mau) {
        Arrays.sort(mau);
        return mau[mau.length / 2];
    }

    /**
     * 1. TRA CUU VE THEO MA (500 - 10.000 ve)
     * Moi moc thuc hien 500 luot tra cuu (~80% Hit, ~20% Miss), lay trung vi 5 luot.
     */
    private static void doTraCuuVe() {
        int[] cacMoc = {500, 1500, 3000, 6000, 10000};
        int soLanTraCuu = 500;
        int soLuotDo = 5;
        LocalDateTime now = LocalDateTime.now();

        System.out.println("\n[1] TRA CUU VE: BangBam O(1) vs Tuyen tinh O(N) (500 luot: ~80% Hit, ~20% Miss)");
        System.out.println("----------------------------------------------------------------------------------------------");
        System.out.printf("%-10s | %-14s | %-14s | %-12s | %-11s | %-10s%n",
                "So ve (N)", "BangBam (ms)", "TuyenTinh(ms)", "Nhanh hon", "Hit", "Va cham");
        System.out.println("----------------------------------------------------------------------------------------------");

        for (int n : cacMoc) {
            BangBam<String, Ve> bangVe = new BangBam<>();
            Ve[] mangVe = new Ve[n];

            for (int i = 0; i < n; i++) {
                String maVe = String.format("VE%05d", i + 1);
                Ve ve = new Ve(maVe, "SC01", "Khach " + i, "0900000000", "A1", 95000, now, TrangThaiVe.DA_DAT);
                bangVe.put(maVe, ve);
                mangVe[i] = ve;
            }

            String[] truyVan = new String[soLanTraCuu];
            for (int i = 0; i < soLanTraCuu; i++) {
                if (i % 5 == 0) {
                    truyVan[i] = String.format("VE%05d", n + 100 + i); // Miss
                } else {
                    truyVan[i] = String.format("VE%05d", ((i * 37) % n) + 1); // Hit
                }
            }

            // Warm-up JVM
            for (int i = 0; i < 200; i++) {
                bangVe.get(truyVan[i % soLanTraCuu]);
            }

            double[] mauBam = new double[soLuotDo];
            double[] mauTuyenTinh = new double[soLuotDo];
            int hitCount = 0;
            int demWarmUp = 0;
            for (int w = 0; w < 5; w++) {
                for (String key : truyVan) {
                    for (int j = 0; j < n; j++) {
                        if (mangVe[j].getMaVe().equals(key)) { demWarmUp++; break; }
                    }
                }
            }
            if (demWarmUp < 0) System.out.println(demWarmUp);

            for (int r = 0; r < soLuotDo; r++) {
                int hit = 0;
                long t1 = System.nanoTime();
                for (int i = 0; i < soLanTraCuu; i++) {
                    if (bangVe.get(truyVan[i]) != null) {
                        hit++;
                    }
                }
                mauBam[r] = (System.nanoTime() - t1) / 1_000_000.0;
                hitCount = hit;

                long t2 = System.nanoTime();
                for (int i = 0; i < soLanTraCuu; i++) {
                    String key = truyVan[i];
                    for (int j = 0; j < n; j++) {
                        if (mangVe[j].getMaVe().equals(key)) {
                            break;
                        }
                    }
                }
                mauTuyenTinh[r] = (System.nanoTime() - t2) / 1_000_000.0;
            }

            double msBangBam = tinhTrungVi(mauBam);
            double msTuyenTinh = tinhTrungVi(mauTuyenTinh);
            double nhanhHon = (msBangBam > 0) ? (msTuyenTinh / msBangBam) : 0;
            int soVaCham = bangVe.collisionCount();

            System.out.printf("%-10d | %11.4f ms | %11.4f ms | %9.2fx | %4d/%-6d | %-10d%n",
                    n, msBangBam, msTuyenTinh, nhanhHon, hitCount, soLanTraCuu, soVaCham);
        }
    }

    /**
     * 2. TIM k GHE TRONG LIEN NHAU GAN TAM PHONG NHAT
     * Moc: 1.000, 3.000 (k = 8) | 7.000, 10.000 (k = 12)
     */
    private static void doTimGheGanTam() {
        int[][] cauHinh = {
            {25, 40, 8},     // 1.000 ghe, k = 8
            {50, 60, 8},     // 3.000 ghe, k = 8
            {70, 100, 12},   // 7.000 ghe, k = 12
            {100, 100, 12}   // 10.000 ghe, k = 12
        };
        int soLanLap = 100;
        int soLuotDo = 5;

        System.out.println("\n[2] TIM k GHE GAN TAM: Cua so truot O(m*n) vs Vet can O(m*n*k)");
        System.out.println("----------------------------------------------------------------------------------------------");
        System.out.printf("%-12s | %-7s | %-16s | %-14s | %-12s | %-12s%n",
                "Tong ghe", "Cum (k)", "CuaSoTruot (ms)", "VetCan (ms)", "Nhanh hon", "Toa do dau");
        System.out.println("----------------------------------------------------------------------------------------------");

        for (int[] cfg : cauHinh) {
            int soHang = cfg[0];
            int soCot = cfg[1];
            int k = cfg[2];
            int tongGhe = soHang * soCot;

            SoDoGhe soDo = new SoDoGhe(soHang, soCot);

            // Warm-up JVM
            for (int i = 0; i < 30; i++) {
                soDo.timCumGheLienNhau(k);
                timCumVetCan(soDo, k);
            }

            double[] mauTruot = new double[soLuotDo];
            double[] mauVetCan = new double[soLuotDo];
            int[] viTri = null;

            for (int r = 0; r < soLuotDo; r++) {
                long t1 = System.nanoTime();
                for (int i = 0; i < soLanLap; i++) {
                    viTri = soDo.timCumGheLienNhau(k);
                }
                mauTruot[r] = (System.nanoTime() - t1) / 1_000_000.0;

                long t2 = System.nanoTime();
                for (int i = 0; i < soLanLap; i++) {
                    timCumVetCan(soDo, k);
                }
                mauVetCan[r] = (System.nanoTime() - t2) / 1_000_000.0;
            }

            double msCuaSoTruot = tinhTrungVi(mauTruot);
            double msVetCan = tinhTrungVi(mauVetCan);
            double nhanhHon = (msCuaSoTruot > 0) ? (msVetCan / msCuaSoTruot) : 0;
            String toaDo = (viTri != null) ? ("(" + viTri[0] + ", " + viTri[1] + ")") : "Khong co";

            System.out.printf("%-12d | k = %-3d | %13.4f ms | %11.4f ms | %9.2fx | %-12s%n",
                    tongGhe, k, msCuaSoTruot, msVetCan, nhanhHon, toaDo);
        }
    }

    /**
     * Ham vet can O(m * n * k) doc truc tiep tren SoDoGhe de so sanh cong bang voi Cua so truot.
     */
    private static int[] timCumVetCan(SoDoGhe soDo, int k) {
        int m = soDo.getSoHang();
        int n = soDo.getSoCot();
        double bestDist = Double.MAX_VALUE;
        int bestR = -1, bestC = -1;

        for (int r = 0; r < m; r++) {
            for (int c = 0; c <= n - k; c++) {
                boolean duTrong = true;
                for (int j = 0; j < k; j++) {
                    if (soDo.getTrangThai(r, c + j) != TrangThaiGhe.TRONG) {
                        duTrong = false;
                        break;
                    }
                }
                if (duTrong) {
                    double dist = soDo.tinhBinhPhuongKhoangCachTam(r, c, k);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestR = r;
                        bestC = c;
                    }
                }
            }
        }
        return (bestR == -1) ? null : new int[]{bestR, bestC};
    }

    /**
     * 3. HANG DOI FIFO (500 - 10.000 luot offer + poll)
     * So sanh HangDoi mang vong dong (O(1) khau hao) voi Hang doi mang thuong (poll O(N)).
     */
    private static void doHangDoiFIFO() {
        int[] cacMoc = {500, 2000, 5000, 10000};
        int soLuotDo = 5;

        System.out.println("\n[3] HANG DOI FIFO: Mang vong O(1) vs Mang thuong O(N)");
        System.out.println("----------------------------------------------------------------------------------------------");
        System.out.printf("%-12s | %-18s | %-18s | %-14s%n",
                "So luot (W)", "Mang vong (ms)", "Mang thuong (ms)", "Nhanh hon");
        System.out.println("----------------------------------------------------------------------------------------------");

        for (int n : cacMoc) {
            double[] mauVong = new double[soLuotDo];
            double[] mauThuong = new double[soLuotDo];

            for (int r = 0; r < soLuotDo; r++) {
                // 1. Do HangDoi mang vong (offer + poll)
                HangDoi<String> hangDoiVong = new HangDoi<>();
                long t1 = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    hangDoiVong.offer("Khach_" + i);
                }
                for (int i = 0; i < n; i++) {
                    hangDoiVong.poll();
                }
                mauVong[r] = (System.nanoTime() - t1) / 1_000_000.0;

                // 2. Do Hang doi mang thuong (them cuoi O(1), lay dau dich trai O(N))
                String[] mangThuong = new String[n];
                int size = 0;
                long t2 = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    mangThuong[size++] = "Khach_" + i;
                }
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < size - 1; j++) {
                        mangThuong[j] = mangThuong[j + 1];
                    }
                    mangThuong[--size] = null;
                }
                mauThuong[r] = (System.nanoTime() - t2) / 1_000_000.0;
            }

            double msMangVong = tinhTrungVi(mauVong);
            double msMangThuong = tinhTrungVi(mauThuong);
            double nhanhHon = (msMangVong > 0) ? (msMangThuong / msMangVong) : 0;

            System.out.printf("%-12d | %15.4f ms | %15.4f ms | %11.2fx%n",
                    n, msMangVong, msMangThuong, nhanhHon);
        }
    }
}
