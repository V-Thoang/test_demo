package mohinh;

import java.time.LocalDateTime;

public class LuotCho{
    private final String maLuot;
    private final String maSuat;
    private final String tenKhach;
    private final String soDienThoai;
    private final int soGheMuonDat;
    private final boolean canLienNhau;
    private final LocalDateTime thoiGianDangKy;

    public LuotCho(String maLuot, String maSuat, String tenKhach, String soDienThoai,
                   int soGheMuonDat, boolean canLienNhau, LocalDateTime thoiGianDangKy){
        this.maLuot = maLuot;
        this.maSuat = maSuat;
        this.tenKhach = tenKhach;
        this.soDienThoai = soDienThoai;
        this.soGheMuonDat = soGheMuonDat;
        this.canLienNhau = canLienNhau;
        this.thoiGianDangKy =thoiGianDangKy;
    }

    public String getMaLuot(){
        return maLuot;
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

    public int getSoGheMuonDat(){
        return soGheMuonDat;
    }

    public boolean isCanLienNhau(){
        return canLienNhau;
    }

    public LocalDateTime getThoiGianDangKy(){
        return thoiGianDangKy;
    }

    @Override
    public String toString(){
        return maLuot + " | " + tenKhach + " (" + soDienThoai + ") - Can " + soGheMuonDat + "ghe";
    }
}