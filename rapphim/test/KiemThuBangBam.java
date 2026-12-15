import cautruc.BangBam;

public class KiemThuBangBam {
    static void chay() {
        BangBam<KhoaVaCham, Integer> bang = new BangBam<>();
        for (int i = 0; i < 1000; i++) bang.put(new KhoaVaCham(i), i * 2);
        KiemThuHoTro.bangNhau(bang.size(), 1000, "Bảng băm lưu đủ phần tử sau khi mở rộng");
        for (int i = 0; i < 1000; i++) {
            KiemThuHoTro.bangNhau(bang.get(new KhoaVaCham(i)), i * 2, "Tra cứu khóa va chạm " + i);
        }
        KiemThuHoTro.bangNhau(bang.put(new KhoaVaCham(10), 99), 20, "put trả giá trị cũ khi cập nhật");
        KiemThuHoTro.bangNhau(bang.get(new KhoaVaCham(10)), 99, "Giá trị được cập nhật");
        KiemThuHoTro.bangNhau(bang.remove(new KhoaVaCham(10)), 99, "Xóa khóa va chạm");
        KiemThuHoTro.dung(!bang.containsKey(new KhoaVaCham(10)), "Khóa đã xóa không còn trong bảng");
        KiemThuHoTro.bangNhau(bang.size(), 999, "Kích thước sau khi xóa");
        KiemThuHoTro.nemRa(NullPointerException.class, () -> bang.put(null, 1), "Từ chối khóa null");
    }

    private static final class KhoaVaCham {
        private final int giaTri;
        private KhoaVaCham(int giaTri) { this.giaTri = giaTri; }
        @Override public int hashCode() { return 7; }
        @Override public boolean equals(Object other) {
            return other instanceof KhoaVaCham khoa && giaTri == khoa.giaTri;
        }
    }
}
