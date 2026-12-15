public class KiemThuDuAn {
    public static void main(String[] args) throws Exception {
        chay("hash table", KiemThuBangBam::chay);
        chay("FIFO queue", KiemThuHangDoi::chay);
        chay("seat map and search algorithms", KiemThuSoDoGhe::chay);
        chay("CSV read/write", KiemThuDocDuLieu::chay);
        chay("booking, waiting list, seat holds", KiemThuDatVe::chay);
        System.out.println("ALL TESTS PASSED");
    }

    private static void chay(String ten, BuocKiemThu kiemThu) throws Exception {
        kiemThu.chay();
        System.out.println("[PASS] " + ten);
    }

    @FunctionalInterface
    private interface BuocKiemThu {
        void chay() throws Exception;
    }
}
