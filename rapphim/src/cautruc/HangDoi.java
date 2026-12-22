package cautruc;

public class HangDoi<T> {
    private Object[] a;
    private int head;
    private int size;

    public HangDoi() {
        this(8);
    }

    public HangDoi(int cap) {
        int sucChua = Math.max(1, cap);
        this.a = new Object[sucChua];
        this.head = 0;
        this.size = 0;
    }

    public void enqueue(T x) {
        if (x == null) {
            throw new IllegalArgumentException("Phan tu khong duoc null");
        }
        if (size == a.length) {
            tangKichThuoc();
        }
        a[(head + size) % a.length] = x;
        size++;
    }

    public void offer(T x) {
        enqueue(x);
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (size == 0) {
            return null;
        }
        T x = (T) a[head];
        a[head] = null;
        head = (head + 1) % a.length;
        size--;
        return x;
    }

    public T poll() {
        return dequeue();
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (size == 0) {
            return null;
        }
        return (T) a[head];
    }

    @SuppressWarnings("unchecked")
    public T getAt(int i) {
        if (i < 0 || i >= size) {
            throw new IndexOutOfBoundsException("Chi so khong hop le: " + i);
        }
        return (T) a[(head + i) % a.length];
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return a.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void tangKichThuoc() {
        Object[] b = new Object[a.length * 2];
        for (int i = 0; i < size; i++) {
            b[i] = a[(head + i) % a.length];
        }
        a = b;
        head = 0;
    }
}