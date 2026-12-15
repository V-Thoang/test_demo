package cautruc;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** Hàng đợi FIFO tự cài đặt bằng danh sách liên kết đơn. */
public class HangDoi<T> implements Iterable<T> {
    private Node<T> dau;
    private Node<T> cuoi;
    private int kichThuoc;

    /** Thêm cuối hàng; O(1). */
    public void enqueue(T giaTri) {
        if (giaTri == null) throw new IllegalArgumentException("Không thể thêm null vào hàng đợi.");
        Node<T> moi = new Node<>(giaTri);
        if (cuoi == null) dau = moi;
        else cuoi.next = moi;
        cuoi = moi;
        kichThuoc++;
    }

    /** Lấy và xóa phần tử đầu hàng; O(1). */
    public T dequeue() {
        if (dau == null) throw new NoSuchElementException("Hàng đợi đang rỗng.");
        T giaTri = dau.value;
        dau = dau.next;
        if (dau == null) cuoi = null;
        kichThuoc--;
        return giaTri;
    }

    /** Xem đầu hàng mà không xóa; O(1). */
    public T peek() {
        if (dau == null) throw new NoSuchElementException("Hàng đợi đang rỗng.");
        return dau.value;
    }

    public boolean isEmpty() { return dau == null; }
    public int size() { return kichThuoc; }

    public List<T> toList() {
        List<T> ketQua = new ArrayList<>(kichThuoc);
        for (T giaTri : this) ketQua.add(giaTri);
        return ketQua;
    }

    public void clear() {
        dau = null;
        cuoi = null;
        kichThuoc = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> hienTai = dau;

            @Override public boolean hasNext() { return hienTai != null; }

            @Override
            public T next() {
                if (hienTai == null) throw new NoSuchElementException();
                T giaTri = hienTai.value;
                hienTai = hienTai.next;
                return giaTri;
            }
        };
    }

    private static final class Node<T> {
        private final T value;
        private Node<T> next;
        private Node(T value) { this.value = value; }
    }
}
