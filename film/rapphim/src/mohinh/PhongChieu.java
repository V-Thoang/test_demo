package mohinh;

public class PhongChieu{
    private final String maPhong;
    private final String tenPhong;
    private final int soHang;
    private final int soCot;
    private final String loaiPhong;

    public PhongChieu(String maPhong, String tenPhong, int soHang, int soCot, String loaiPhong){
        this.maPhong = maPhong;
        this.tenPhong = tenPhong;
        this.soHang = soHang;
        this.soCot = soCot;
        this.loaiPhong = loaiPhong;
    }

    public String getMaPhong(){
        return maPhong;
    }

    public String getTenPhong(){
        return tenPhong;
    }

    public int getSoHang(){
        return soHang;
    }

    public int getSoCot(){
        return soCot;
    }

    public String getLoaiPhong(){
        return loaiPhong;
    }

    public int getTongSoGhe(){
        return soHang * soCot;
    }

    @Override
    public String toString(){
        return maPhong + "-" + tenPhong + "(" + loaiPhong + "," + soHang + "x" + soCot + ")";
    }
}