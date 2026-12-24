package mohinh;

public enum TrangThaiVe{
    DA_DAT,
    DA_HUY,
    DANG_GIU;

    public static TrangThaiVe tuChuoi(String s){
        s = s.trim();
        s = s.toUpperCase();
        return TrangThaiVe.valueOf(s);
    }
}