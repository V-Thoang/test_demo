import cautruc.HangDoi;

public class KiemThuHangDoi {

    public static void main(String[] args) {
        kiemTraCoBanFifoVaGetAt();
        kiemTraXoayVongVaGapDoiKhiDay();
        kiemTraNgoaiLe();
        System.out.println("PASS: Tat ca kiem thu HangDoi deu dat.");
    }

    private static void kiemTraCoBanFifoVaGetAt() {
        HangDoi<String> hd = new HangDoi<>();
        kiemTra(hd.isEmpty() && hd.size() == 0, "Hang doi moi phai rong");
        kiemTra(hd.peek() == null && hd.dequeue() == null, "peek/dequeue tren hang doi rong phai tra ve null");

        hd.enqueue("Khach1");
        hd.enqueue("Khach2");
        hd.enqueue("Khach3");

        kiemTra(!hd.isEmpty() && hd.size() == 3, "size() phai bang 3");
        kiemTra("Khach1".equals(hd.peek()), "peek() phai la Khach1");
        kiemTra("Khach1".equals(hd.getAt(0)), "getAt(0) phai la Khach1");
        kiemTra("Khach2".equals(hd.getAt(1)), "getAt(1) phai la Khach2");
        kiemTra("Khach3".equals(hd.getAt(2)), "getAt(2) phai la Khach3");
        kiemTra(hd.size() == 3, "getAt() khong duoc xoa phan tu");

        kiemTra("Khach1".equals(hd.dequeue()), "dequeue lan 1 phai la Khach1");
        kiemTra("Khach2".equals(hd.dequeue()), "dequeue lan 2 phai la Khach2");
        kiemTra("Khach3".equals(hd.dequeue()), "dequeue lan 3 phai la Khach3");
        kiemTra(hd.isEmpty() && hd.size() == 0, "Sau khi dequeue het, hang doi phai rong");
    }

    private static void kiemTraXoayVongVaGapDoiKhiDay() {
        HangDoi<Integer> hd = new HangDoi<>(4);
        kiemTra(hd.capacity() == 4, "Suc chua ban dau phai la 4");

        hd.enqueue(1);
        hd.enqueue(2);
        hd.enqueue(3);
        kiemTra(hd.dequeue() == 1, "dequeue phai ra 1");
        kiemTra(hd.dequeue() == 2, "dequeue phai ra 2");

        // head luc nay dang o giua mang; them 3,4,5,6 de xoay vong va kich hoat gap doi -> 8
        hd.enqueue(4);
        hd.enqueue(5);
        hd.enqueue(6);
        kiemTra(hd.size() == 4 && hd.capacity() == 4, "Van vua trong mang vong suc chua 4");
        kiemTra(hd.getAt(0) == 3 && hd.getAt(3) == 6, "getAt khi xoay vong phai dung thu tu 3..6");

        for (int i = 7; i <= 20; i++) {
            hd.enqueue(i);
        }
        kiemTra(hd.size() == 18, "size() phai bang 18");
        kiemTra(hd.capacity() >= 18, "Suc chua phai tu dong gap doi khi day");

        for (int i = 0; i < hd.size(); i++) {
            kiemTra(hd.getAt(i) == i + 3, "getAt(" + i + ") sai thu tu sau khi mo rong");
        }
        for (int expected = 3; expected <= 20; expected++) {
            kiemTra(hd.dequeue() == expected, "dequeue sai tai gia tri " + expected);
        }
        kiemTra(hd.isEmpty(), "Sau khi lay het 18 phan tu, hang doi phai rong");
    }

    private static void kiemTraNgoaiLe() {
        HangDoi<String> hd = new HangDoi<>();
        hd.enqueue("A");

        boolean loiNull = false;
        try {
            hd.enqueue(null);
        } catch (IllegalArgumentException ex) {
            loiNull = true;
        }
        kiemTra(loiNull, "enqueue(null) phai nem IllegalArgumentException");

        boolean loiIndexAm = false;
        try {
            hd.getAt(-1);
        } catch (IndexOutOfBoundsException ex) {
            loiIndexAm = true;
        }
        kiemTra(loiIndexAm, "getAt(-1) phai nem IndexOutOfBoundsException");

        boolean loiIndexVuot = false;
        try {
            hd.getAt(1);
        } catch (IndexOutOfBoundsException ex) {
            loiIndexVuot = true;
        }
        kiemTra(loiIndexVuot, "getAt(size) phai nem IndexOutOfBoundsException");
    }

    private static void kiemTra(boolean dieuKien, String thongBao) {
        assert dieuKien : thongBao;
        if (!dieuKien) {
            throw new AssertionError(thongBao);
        }
    }
}
