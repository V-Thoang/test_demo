package mohinh;

public class SoDoGhe {
    private final int soHang;
    private final int soCot;
    private final TrangThaiGhe[][] ghe;

    public SoDoGhe(int soHang, int soCot) {
        this.soHang = soHang;
        this.soCot = soCot;
        this.ghe = new TrangThaiGhe[soHang][soCot];
        for (int r = 0; r < soHang; r++) {
            for (int c = 0; c < soCot; c++) {
                ghe[r][c] = TrangThaiGhe.TRONG;
            }
        }
    }

    public int getSoHang() {
        return soHang;
    }

    public int getSoCot() {
        return soCot;
    }

    public TrangThaiGhe getTrangThai(int r, int c) {
        return ghe[r][c];
    }

    public void setTrangThai(int r, int c, TrangThaiGhe tt) {
        ghe[r][c] = tt;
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

    public int demGheDangGiu(){
        int dem = 0;
        for (int r = 0; r < soHang; r++){
            for (int c = 0; c < soCot; c++){
                if (ghe[r][c] == TrangThaiGhe.DANG_GIU){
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
        double tamHang = (soHang - 1) / 2.0;
        double tamCot = (soCot - 1) / 2.0;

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
                double tamCum = (k - 1) / 2.0;
                double dist = (r - tamHang) * (r - tamHang) + (tamCum - tamCot) * (tamCum - tamCot);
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
                    double tamCum = c + (k - 1) / 2.0;
                    double dist = (r - tamHang) * (r - tamHang) + (tamCum - tamCot) * (tamCum - tamCot);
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
}