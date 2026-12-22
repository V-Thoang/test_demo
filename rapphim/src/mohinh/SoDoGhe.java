package mohinh;

import ngoaile.HetGheException;
import ngoaile.VeKhongHopLeException;

public class SoDoGhe {
    private final int soHang;
    private final int soCot;
    private final TrangThaiGhe[][] ghe;
    private final String[][] maVeGhe;

    public SoDoGhe(int soHang, int soCot) {
        this.soHang = soHang;
        this.soCot = soCot;
        this.ghe = new TrangThaiGhe[soHang][soCot];
        this.maVeGhe = new String[soHang][soCot];
        for (int r = 0; r < soHang; r++) {
            for (int c = 0; c < soCot; c++) {
                ghe[r][c] = TrangThaiGhe.TRONG;
            }
        }
    }

    private void kiemTraToaDo(int r, int c) {
        if (r < 0 || r >= soHang || c < 0 || c >= soCot) {
            throw new VeKhongHopLeException("Toa do ghe ngoai pham vi: (" + r + "," + c + ")");
        }
    }

    public int getSoHang() {
        return soHang;
    }

    public int getSoCot() {
        return soCot;
    }

    public TrangThaiGhe getTrangThai(int r, int c) {
        kiemTraToaDo(r, c);
        return ghe[r][c];
    }

    public void setTrangThai(int r, int c, TrangThaiGhe tt) {
        kiemTraToaDo(r, c);
        ghe[r][c] = tt;
        if (tt == TrangThaiGhe.TRONG) {
            maVeGhe[r][c] = null;
        }
    }

    public static int[] giaiMaGhe(String maGhe) {
        String s = maGhe.trim().toUpperCase();
        int r = s.charAt(0) - 'A';
        int c = Integer.parseInt(s.substring(1)) - 1;
        return new int[]{r, c};
    }

    public static String taoMaGhe(int r, int c) {
        char chu = (char) ('A' + r);
        return "" + chu + (c + 1);
    }

    public int demGheDaDat() {
        int dem = 0;
        for (int r = 0; r < soHang; r++) {
            for (int c = 0; c < soCot; c++) {
                if (ghe[r][c] == TrangThaiGhe.DA_DAT) {
                    dem++;
                }
            }
        }
        return dem;
    }

    public int demGheDangGiu() {
        int dem = 0;
        for (int r = 0; r < soHang; r++) {
            for (int c = 0; c < soCot; c++) {
                if (ghe[r][c] == TrangThaiGhe.DANG_GIU) {
                    dem++;
                }
            }
        }
        return dem;
    }

    public int demGheTrong() {
        int dem = 0;
        for (int r = 0; r < soHang; r++) {
            for (int c = 0; c < soCot; c++) {
                if (ghe[r][c] == TrangThaiGhe.TRONG) {
                    dem++;
                }
            }
        }
        return dem;
    }

    public int[] timCumGheLienNhau(int k) {
        if (k <= 0 || k > soCot) {
            return null;
        }
        int bestR = -1;
        int bestC = -1;
        double bestDist = Double.MAX_VALUE;

        for (int r = 0; r < soHang; r++) {
            int demTrong = 0;
            for (int c = 0; c < k; c++) {
                if (ghe[r][c] == TrangThaiGhe.TRONG) {
                    demTrong++;
                }
            }
            if (demTrong == k) {
                double dist = tinhBinhPhuongKhoangCachTam(r, 0, k);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestR = r;
                    bestC = 0;
                }
            }

            for (int c = 1; c <= soCot - k; c++) {
                if (ghe[r][c - 1] == TrangThaiGhe.TRONG) {
                    demTrong--;
                }
                if (ghe[r][c + k - 1] == TrangThaiGhe.TRONG) {
                    demTrong++;
                }
                if (demTrong == k) {
                    double dist = tinhBinhPhuongKhoangCachTam(r, c, k);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestR = r;
                        bestC = c;
                    }
                }
            }
        }

        if (bestR == -1) {
            return null;
        }
        return new int[]{bestR, bestC};
    }

    public int tongSoGhe() {
        return soHang * soCot;
    }

    public int laySoHang() {
        return soHang;
    }

    public int laySoCot() {
        return soCot;
    }

    public TrangThaiGhe layTrangThai(int r, int c) {
        return getTrangThai(r, c);
    }

    public String layMaVe(int r, int c) {
        kiemTraToaDo(r, c);
        return maVeGhe[r][c];
    }

    public boolean gheTrong(int r, int c) {
        kiemTraToaDo(r, c);
        return ghe[r][c] == TrangThaiGhe.TRONG;
    }

    public int demSoGheDangGiu() {
        return demGheDangGiu();
    }

    public void giuGhe(int r, int c, String maVe) {
        kiemTraToaDo(r, c);
        if (ghe[r][c] != TrangThaiGhe.TRONG) {
            throw new HetGheException("Ghe " + taoMaGhe(r, c) + " khong con trong!");
        }
        ghe[r][c] = TrangThaiGhe.DANG_GIU;
        maVeGhe[r][c] = maVe;
    }

    public void datGhe(int r, int c, String maVe) {
        kiemTraToaDo(r, c);
        boolean cungVeDangGiu = ghe[r][c] == TrangThaiGhe.DANG_GIU
                && maVe != null && maVe.equals(maVeGhe[r][c]);
        if (ghe[r][c] != TrangThaiGhe.TRONG && !cungVeDangGiu) {
            throw new HetGheException("Ghe " + taoMaGhe(r, c) + " da co nguoi dat/giu!");
        }
        ghe[r][c] = TrangThaiGhe.DA_DAT;
        maVeGhe[r][c] = maVe;
    }

    public void huyGhe(int r, int c) {
        kiemTraToaDo(r, c);
        ghe[r][c] = TrangThaiGhe.TRONG;
        maVeGhe[r][c] = null;
    }

    public int[] timNhomGheGanTamNhat(int k) {
        return timCumGheLienNhau(k);
    }

    public double tinhBinhPhuongKhoangCachTam(int r, int c, int k) {
        double tamHang = (soHang - 1) / 2.0;
        double tamCot = (soCot - 1) / 2.0;
        double tamCum = c + (k - 1) / 2.0;
        return (r - tamHang) * (r - tamHang) + (tamCum - tamCot) * (tamCum - tamCot);
    }
}