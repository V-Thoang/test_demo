package mohinh;

public enum TrangThaiGhe{
    TRONG('.'),
    DA_DAT('X'),
    DANG_GIU('?');

    private final char kyHieu;

    TrangThaiGhe(char kyHieu){
        this.kyHieu = kyHieu;
    }

    public char getKyHieu(){
        return kyHieu;
    }
}