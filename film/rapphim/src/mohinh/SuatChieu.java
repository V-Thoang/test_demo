package mohinh;

import cautruc.HangDoi;
import java.time.LocalDateTime;

public class SuatChieu {
    private final String maSuat;
    private final String tenPhim;
    private final PhongChieu phong;
    private final LocalDateTime thoiGianChieu;
    private final double giaCoBan;
    private final SoDoGhe soDoGhe;
    private final HangDoi<LuotCho> hangCho;

    public SuatChieu(String maSuat, String tenPhim, PhongChieu phong,
                     LocalDateTime thoiGianChieu, double giaCoBan) {
        this.maSuat = maSuat;
        this.tenPhim = tenPhim;
        this.phong = phong;
        this.thoiGianChieu = thoiGianChieu;
        this.giaCoBan = giaCoBan;
        this.soDoGhe = new SoDoGhe(phong.getSoHang(), phong.getSoCot());
        this.hangCho = new HangDoi<>();
    }

    public String getMaSuat() {
        return maSuat;
    }

    public String getTenPhim() {
        return tenPhim;
    }

    public PhongChieu getPhong() {
        return phong;
    }

    public LocalDateTime getThoiGianChieu() {
           return thoiGianChieu;
    }

    public double getGiaCoBan(){
        return giaCoBan;
    }

    public SoDoGhe getSoDoGhe(){
        return soDoGhe;
    }

    public HangDoi<LuotCho> getHangCho(){
        return hangCho;
    }

    @Override
    public String toString(){
        return maSuat + " | " + tenPhim + " | Phong: " + phong.getMaPhong() + " | Gio: " + thoiGianChieu + " | Trong: " + soDoGhe.demGheTrong() + "/" + phong.getTongSoGhe();
    }
}