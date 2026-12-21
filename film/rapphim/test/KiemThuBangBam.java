import cautruc.BangBam;

public class KiemThuBangBam {

    private static final class KhoaTrungBam {
        private final String id;

        KhoaTrungBam(String id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 12345;
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof KhoaTrungBam other)) {
                return false;
            }
            return this.id.equals(other.id);
        }
    }

    public static void main(String[] args) {
        kiemTraPutGetContainsSizeValues();
        kiemTraVaChamDayChuyenVaRemove();
        kiemTraRehashKhiVuotHeSoTai075();
        kiemTraKhoaNull();
        System.out.println("PASS: Tat ca kiem thu BangBam deu dat.");
    }

    private static void kiemTraPutGetContainsSizeValues() {
        BangBam<String, Integer> bb = new BangBam<>();
        kiemTra(bb.size() == 0 && bb.isEmpty(), "Bang bam moi phai rong");

        bb.put("VE001", 100);
        bb.put("VE002", 200);
        bb.put("VE003", 300);

        kiemTra(bb.size() == 3, "size() phai bang 3");
        kiemTra(bb.get("VE001") == 100, "get(VE001) phai tra ve 100");
        kiemTra(bb.containsKey("VE002"), "containsKey(VE002) phai true");
        kiemTra(!bb.containsKey("VE999"), "containsKey(VE999) phai false");

        bb.put("VE002", 250);
        kiemTra(bb.size() == 3, "Ghi de key cu khong duoc tang size()");
        kiemTra(bb.get("VE002") == 250, "Gia tri VE002 phai duoc cap nhat thanh 250");

        Object[] vals = bb.values();
        kiemTra(vals.length == 3, "values() phai tra ve mang gom 3 phan tu");
        int tong = 0;
        for (int i = 0; i < vals.length; i++) {
            tong += (Integer) vals[i];
        }
        kiemTra(tong == 100 + 250 + 300, "Tong gia tri trong values() phai dung bang 650");
    }

    private static void kiemTraVaChamDayChuyenVaRemove() {
        BangBam<KhoaTrungBam, String> bb = new BangBam<>(16);
        KhoaTrungBam k1 = new KhoaTrungBam("A");
        KhoaTrungBam k2 = new KhoaTrungBam("B");
        KhoaTrungBam k3 = new KhoaTrungBam("C");

        bb.put(k1, "GiaTriA");
        bb.put(k2, "GiaTriB");
        bb.put(k3, "GiaTriC");

        kiemTra(bb.collisionCount() == 2, "3 key cung bucket phai co 2 va cham noi ket");
        kiemTra("GiaTriB".equals(bb.remove(k2)), "remove(k2) phai tra ve GiaTriB");
        kiemTra(!bb.containsKey(k2) && bb.get(k2) == null, "Sau remove, k2 khong con trong bang");
        kiemTra("GiaTriA".equals(bb.get(k1)), "k1 van phai truy xuat duoc sau khi xoa nut giua");
        kiemTra("GiaTriC".equals(bb.get(k3)), "k3 van phai truy xuat duoc sau khi xoa nut giua");
        kiemTra(bb.remove(k2) == null, "remove khoa khong ton tai phai tra ve null");
        kiemTra(bb.size() == 2, "size() con lai phai la 2");
    }

    private static void kiemTraRehashKhiVuotHeSoTai075() {
        BangBam<String, Integer> bb = new BangBam<>(16);
        kiemTra(bb.capacity() == 16, "Suc chua ban dau phai la 16");

        // 12/16 = 0.75 (chua vuot), den phan tu thu 13 (13/16 = 0.8125 > 0.75) phai nhan doi thanh 32
        for (int i = 1; i <= 12; i++) {
            bb.put("K" + i, i);
        }
        kiemTra(bb.capacity() == 16, "Tai 12/16 (0.75) khong duoc rehash som");

        bb.put("K13", 13);
        kiemTra(bb.capacity() == 32, "Tai 13/16 (> 0.75) phai tu dong nhan doi suc chua thanh 32");

        for (int i = 14; i <= 200; i++) {
            bb.put("K" + i, i * 10);
        }
        kiemTra(bb.size() == 200, "size() phai bang 200");
        kiemTra(bb.capacity() >= 256, "Suc chua phai tiep tuc nhan doi theo nguong 0.75");
        for (int i = 14; i <= 200; i++) {
            Integer v = bb.get("K" + i);
            kiemTra(v != null && v == i * 10, "Gia tri sau rehash bi sai tai K" + i);
        }
        for (int i = 1; i <= 13; i++) {
            Integer v = bb.get("K" + i);
            kiemTra(v != null && v == i, "Gia tri cu sau rehash bi sai tai K" + i);
        }
        bb.clear();
        kiemTra(bb.isEmpty() && bb.size() == 0, "Sau clear() bang bam phai rong");
    }

    private static void kiemTraKhoaNull() {
        BangBam<String, String> bb = new BangBam<>();
        boolean daNemLoi = false;
        try {
            bb.put(null, "X");
        } catch (IllegalArgumentException ex) {
            daNemLoi = true;
        }
        kiemTra(daNemLoi, "put(null, ...) phai nem IllegalArgumentException");
    }

    private static void kiemTra(boolean dieuKien, String thongBao) {
        assert dieuKien : thongBao;
        if (!dieuKien) {
            throw new AssertionError(thongBao);
        }
    }
}
