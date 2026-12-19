package dulieu_io;

import cautruc.BangBam;
import mohinh.LuotCho;
import mohinh.PhongChieu;
import mohinh.SoDoGhe;
import mohinh.SuatChieu;
import mohinh.TrangThaiGhe;
import mohinh.TrangThaiVe;
import mohinh.Ve;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DocDuLieu {
    private static final DateTimeFormatter DINH_DANG_PHUT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DINH_DANG_GIAY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static LocalDateTime parseThoiGian(String s) {
        s = s.trim();
        if (s.contains("T")) {
            return LocalDateTime.parse(s);
        }
        if (s.length() == 16) {
            return LocalDateTime.parse(s, DINH_DANG_PHUT);
        }
        return LocalDateTime.parse(s, DINH_DANG_GIAY);
    }

    //maPhong,tenPhong,soHang,soCot
    public static BangBam<String, PhongChieu> docPhong(String duongDan) throws IOException {
        BangBam<String, PhongChieu> bangPhong = new BangBam<>();
        try (BufferedReader br = new BufferedReader(new FileReader(duongDan))) {
            String dong = br.readLine();
            while ((dong = br.readLine()) != null) {
                if (dong.trim().isEmpty()) {
                    continue;
                }
                String[] parts = dong.split(",");
                String maPhong = parts[0].trim();
                String tenPhong = parts[1].trim();
                int soHang = Integer.parseInt(parts[2].trim());
                int soCot = Integer.parseInt(parts[3].trim());
                String loaiPhong =parts[4].trim();

                PhongChieu pc = new PhongChieu(maPhong, tenPhong, soHang, soCot, loaiPhong);
                bangPhong.put(maPhong, pc);
            }
        }
        return bangPhong;
    }

    //maSuat,maPhong,tenPhim,gioChieu,giaCoBan
    public static BangBam<String, SuatChieu> docSuat(String duongDan, BangBam<String, PhongChieu> bangPhong) throws IOException {
        BangBam<String, SuatChieu> bangSuat = new BangBam<>();
        try (BufferedReader br = new BufferedReader(new FileReader(duongDan))) {
            String dong = br.readLine();
            while ((dong = br.readLine()) != null) {
                if (dong.trim().isEmpty()) {
                    continue;
                }
                String[] parts = dong.split(",");
                String maSuat = parts[0].trim();
                String maPhong = parts[1].trim();
                String tenPhim = parts[2].trim();
                LocalDateTime gioChieu = parseThoiGian(parts[3]);
                double giaCoBan = Double.parseDouble(parts[4].trim());

                PhongChieu pc = bangPhong.get(maPhong);
                if (pc != null) {
                    SuatChieu sc = new SuatChieu(maSuat, tenPhim, pc, gioChieu, giaCoBan);
                    bangSuat.put(maSuat, sc);
                }
            }
        }
        return bangSuat;
    }

    //maVe,maSuat,tenKhach,sdt,maGhe,gia,thoiGianDat,trangThai
    public static BangBam<String, Ve> docVe(String duongDan, BangBam<String, SuatChieu> bangSuat) throws IOException {
        BangBam<String, Ve> bangVe = new BangBam<>();
        try (BufferedReader br = new BufferedReader(new FileReader(duongDan))) {
            String dong = br.readLine();
            while ((dong = br.readLine()) != null) {
                if (dong.trim().isEmpty()) {
                    continue;
                }
                String[] parts = dong.split(",");
                String maVe = parts[0].trim();
                String maSuat = parts[1].trim();
                String tenKhach = parts[2].trim();
                String sdt = parts[3].trim();
                String maGhe = parts[4].trim().toUpperCase();
                double gia = Double.parseDouble(parts[5].trim());
                LocalDateTime thoiGianDat = parseThoiGian(parts[6]);
                TrangThaiVe trangThai = TrangThaiVe.valueOf(parts[7].trim().toUpperCase());

                Ve ve = new Ve(maVe, maSuat, tenKhach, sdt, maGhe, gia, thoiGianDat, trangThai);
                bangVe.put(maVe, ve);

                SuatChieu sc = bangSuat.get(maSuat);
                if (sc != null && trangThai != TrangThaiVe.DA_HUY) {
                    int[] viTri = SoDoGhe.giaiMaGhe(maGhe);
                    if (trangThai == TrangThaiVe.DANG_GIU) {
                        sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.DANG_GIU);
                    } else {
                        sc.getSoDoGhe().setTrangThai(viTri[0], viTri[1], TrangThaiGhe.DA_DAT);
                    }
                }
            }
        }
        return bangVe;
    }

    //maLuot,maSuat,tenKhach,sdt,soGheMuonDat,uuTienLienNhau,thoiGianDangKy
    public static void docHangCho(String duongDan, BangBam<String, SuatChieu> bangSuat) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(duongDan))) {
            String dong = br.readLine();
            while ((dong = br.readLine()) != null) {
                if (dong.trim().isEmpty()) {
                    continue;
                }
                String[] parts = dong.split(",");
                String maLuot = parts[0].trim();
                String maSuat = parts[1].trim();
                String tenKhach = parts[2].trim();
                String sdt = parts[3].trim();
                int soGheMuonDat = Integer.parseInt(parts[4].trim());
                boolean uuTienLienNhau = Boolean.parseBoolean(parts[5].trim());
                LocalDateTime thoiGianDangKy = parseThoiGian(parts[6]);

                SuatChieu sc = bangSuat.get(maSuat);
                if (sc != null) {
                    LuotCho lc = new LuotCho(maLuot, maSuat, tenKhach, sdt, soGheMuonDat, uuTienLienNhau, thoiGianDangKy);
                    sc.getHangCho().offer(lc);
                }
            }
        }
    }
}