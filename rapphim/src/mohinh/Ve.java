package mohinh;

import java.time.LocalDateTime;
import java.util.Locale;

public class Ve{
    private final String maVe;
    private final String maSuat;
    private final String tenKhach;
    private final String soDienThoai;
    private final String maGhe;
    private final double giaVe;
    private final LocalDateTime thoiGianDat;
    private TrangThaiVe trangThai;

    public Ve(String maVe, String maSuat, String tenKhach, String soDienThoai, String maGhe,
              double giaVe, LocalDateTime thoiGianDat, TrangThaiVe trangThai){
        this.maVe = maVe;
        this.maSuat = maSuat;
        this.tenKhach = tenKhach;
        this.soDienThoai = soDienThoai;
        this.maGhe = maGhe;
        this.giaVe = giaVe;
        this.thoiGianDat = thoiGianDat;
        this.trangThai = trangThai;
    }

    public String getMaVe(){

        return maVe;
    }

    public String getMaSuat(){
        return maSuat;
    }

    public String getTenKhach(){

        return tenKhach;
    }

    public String getSoDienThoai(){

        return soDienThoai;
    }

    public String getMaGhe(){

        return maGhe;
    }

    public double getGiaVe(){

        return giaVe;
    }

    public LocalDateTime getThoiGianDat(){

        return thoiGianDat;
    }

    public TrangThaiVe getTrangThai(){

        return trangThai;
    }

    public void setTrangThai(TrangThaiVe trangThai){

        this.trangThai = trangThai;
    }

    @Override
    public String toString(){
        return String.format(Locale.US, "%s | Suat: %s | Ghe: %s | Khach: %s | Gia: %.0f | %s",
                maVe, maSuat, maGhe, tenKhach, giaVe, trangThai);
    }
}