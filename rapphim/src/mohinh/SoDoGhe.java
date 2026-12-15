package mohinh;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Mảng hai chiều quản lý tình trạng ghế của riêng một suất chiếu. */
public class SoDoGhe {
    private final TrangThaiGhe[][] ghe;

    public SoDoGhe(int soHang, int soGheMoiHang) {
        if (soHang < 1 || soGheMoiHang < 1) {
            throw new IllegalArgumentException("Sơ đồ phải có ít nhất một hàng và một ghế mỗi hàng.");
        }
        if (soHang > 100 || soGheMoiHang > 200) {
            throw new IllegalArgumentException("Sơ đồ tối đa là 100 hàng × 200 ghế mỗi hàng.");
        }
        ghe = new TrangThaiGhe[soHang][soGheMoiHang];
        for (int i = 0; i < soHang; i++) {
            for (int j = 0; j < soGheMoiHang; j++) {
                ghe[i][j] = TrangThaiGhe.TRONG;
            }
        }
    }

    public int getSoHang() { return ghe.length; }
    public int getSoGheMoiHang() { return ghe[0].length; }
    public int getTongSoGhe() { return getSoHang() * getSoGheMoiHang(); }

    public TrangThaiGhe getTrangThai(int hang, int cot) {
        kiemTraToaDo(hang, cot);
        return ghe[hang][cot];
    }

    public void datTrangThai(int hang, int cot, TrangThaiGhe trangThai) {
        kiemTraToaDo(hang, cot);
        if (trangThai == null) {
            throw new IllegalArgumentException("Trạng thái ghế không được null.");
        }
        ghe[hang][cot] = trangThai;
    }

    public void datTrangThai(List<String> maGhe, TrangThaiGhe trangThai) {
        List<int[]> toaDo = new ArrayList<>(maGhe.size());
        for (String ma : maGhe) {
            toaDo.add(toaDoGhe(ma));
        }
        for (int[] diem : toaDo) {
            datTrangThai(diem[0], diem[1], trangThai);
        }
    }

    public int demTrangThai(TrangThaiGhe trangThai) {
        int dem = 0;
        for (TrangThaiGhe[] hang : ghe) {
            for (TrangThaiGhe trangThaiGhe : hang) {
                if (trangThaiGhe == trangThai) dem++;
            }
        }
        return dem;
    }

    public List<String> layMaGhe(TrangThaiGhe trangThai) {
        List<String> ketQua = new ArrayList<>();
        for (int i = 0; i < ghe.length; i++) {
            for (int j = 0; j < ghe[i].length; j++) {
                if (ghe[i][j] == trangThai) ketQua.add(tenGhe(i, j));
            }
        }
        return ketQua;
    }

    /**
     * Tìm k ghế TRỐNG liền nhau gần tâm phòng nhất bằng cửa sổ trượt.
     * Thời gian O(m × n), bộ nhớ phụ O(1).
     */
    public Optional<CumGhe> timCumGheTrongGanTam(int k) {
        if (k < 1 || k > getSoGheMoiHang()) {
            throw new IllegalArgumentException("Số ghế cần tìm phải từ 1 đến " + getSoGheMoiHang() + ".");
        }

        CumGhe totNhat = null;
        long khoangCachNhoNhat = Long.MAX_VALUE;
        int soCot = getSoGheMoiHang();

        for (int i = 0; i < ghe.length; i++) {
            int soGheKhongTrong = 0;
            for (int j = 0; j < k; j++) {
                if (ghe[i][j] != TrangThaiGhe.TRONG) soGheKhongTrong++;
            }

            for (int cotBatDau = 0; cotBatDau <= soCot - k; cotBatDau++) {
                if (cotBatDau > 0) {
                    if (ghe[i][cotBatDau - 1] != TrangThaiGhe.TRONG) soGheKhongTrong--;
                    if (ghe[i][cotBatDau + k - 1] != TrangThaiGhe.TRONG) soGheKhongTrong++;
                }
                if (soGheKhongTrong == 0) {
                    long deltaHang = 2L * i - (getSoHang() - 1L);
                    long deltaCot = 2L * cotBatDau + k - 1L - (soCot - 1L);
                    long khoangCach = deltaHang * deltaHang + deltaCot * deltaCot;
                    if (khoangCach < khoangCachNhoNhat) {
                        khoangCachNhoNhat = khoangCach;
                        totNhat = new CumGhe(i, cotBatDau, k);
                    }
                }
            }
        }
        return Optional.ofNullable(totNhat);
    }

    public static String tenGhe(int hang, int cot) {
        if (hang < 0 || cot < 0) throw new IllegalArgumentException("Tọa độ ghế không hợp lệ.");
        return tenHang(hang) + String.format(java.util.Locale.ROOT, "%02d", cot + 1);
    }

    public static String tenHang(int chiSoHang) {
        if (chiSoHang < 0) throw new IllegalArgumentException("Chỉ số hàng không hợp lệ.");
        StringBuilder ten = new StringBuilder();
        int n = chiSoHang;
        do {
            ten.append((char) ('A' + n % 26));
            n = n / 26 - 1;
        } while (n >= 0);
        return ten.reverse().toString();
    }

    /** Chuyển mã dạng A01, AA12 thành cặp chỉ số hàng/cột. */
    public int[] toaDoGhe(String maGhe) {
        if (maGhe == null) throw new IllegalArgumentException("Mã ghế không được để trống.");
        String ma = maGhe.trim().toUpperCase(java.util.Locale.ROOT);
        int viTriChuoi = 0;
        int hang = 0;
        while (viTriChuoi < ma.length() && ma.charAt(viTriChuoi) >= 'A' && ma.charAt(viTriChuoi) <= 'Z') {
            hang = hang * 26 + (ma.charAt(viTriChuoi) - 'A' + 1);
            viTriChuoi++;
        }
        if (viTriChuoi == 0 || viTriChuoi == ma.length()) {
            throw new IllegalArgumentException("Mã ghế không hợp lệ: " + maGhe);
        }
        int cot;
        try {
            cot = Integer.parseInt(ma.substring(viTriChuoi)) - 1;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Mã ghế không hợp lệ: " + maGhe);
        }
        int chiSoHang = hang - 1;
        kiemTraToaDo(chiSoHang, cot);
        return new int[]{chiSoHang, cot};
    }

    private void kiemTraToaDo(int hang, int cot) {
        if (hang < 0 || hang >= ghe.length || cot < 0 || cot >= ghe[0].length) {
            throw new IllegalArgumentException("Tọa độ ghế nằm ngoài sơ đồ.");
        }
    }
}
