package cautruc;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Bảng băm tự cài đặt với chaining (danh sách liên kết riêng cho mỗi bucket).
 * Thao tác trung bình O(1); trường hợp va chạm xấu nhất O(n).
 */
public class BangBam<K, V> {
    private static final double HE_SO_TAI_TOI_DA = 0.75;
    private Node<K, V>[] buckets;
    private int kichThuoc;

    @SuppressWarnings("unchecked")
    public BangBam() {
        buckets = (Node<K, V>[]) new Node<?, ?>[16];
    }

    public int size() { return kichThuoc; }
    public boolean isEmpty() { return kichThuoc == 0; }

    public V put(K key, V value) {
        Objects.requireNonNull(key, "Khóa không được null.");
        Objects.requireNonNull(value, "Giá trị không được null.");
        int index = chiSoBucket(key, buckets.length);
        for (Node<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                V giaTriCu = node.value;
                node.value = value;
                return giaTriCu;
            }
        }
        if (kichThuoc + 1 > buckets.length * HE_SO_TAI_TOI_DA) {
            moRong();
            index = chiSoBucket(key, buckets.length);
        }
        buckets[index] = new Node<>(key, value, buckets[index]);
        kichThuoc++;
        return null;
    }

    public V get(K key) {
        if (key == null) return null;
        for (Node<K, V> node = buckets[chiSoBucket(key, buckets.length)]; node != null; node = node.next) {
            if (node.key.equals(key)) return node.value;
        }
        return null;
    }

    public boolean containsKey(K key) {
        if (key == null) return false;
        for (Node<K, V> node = buckets[chiSoBucket(key, buckets.length)]; node != null; node = node.next) {
            if (node.key.equals(key)) return true;
        }
        return false;
    }

    public V remove(K key) {
        if (key == null) return null;
        int index = chiSoBucket(key, buckets.length);
        Node<K, V> truoc = null;
        Node<K, V> hienTai = buckets[index];
        while (hienTai != null) {
            if (hienTai.key.equals(key)) {
                if (truoc == null) buckets[index] = hienTai.next;
                else truoc.next = hienTai.next;
                kichThuoc--;
                return hienTai.value;
            }
            truoc = hienTai;
            hienTai = hienTai.next;
        }
        return null;
    }

    public List<K> keys() {
        List<K> ketQua = new ArrayList<>(kichThuoc);
        for (Node<K, V> bucket : buckets) {
            for (Node<K, V> node = bucket; node != null; node = node.next) ketQua.add(node.key);
        }
        return ketQua;
    }

    public List<V> values() {
        List<V> ketQua = new ArrayList<>(kichThuoc);
        for (Node<K, V> bucket : buckets) {
            for (Node<K, V> node = bucket; node != null; node = node.next) ketQua.add(node.value);
        }
        return ketQua;
    }

    public void clear() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = null;
        kichThuoc = 0;
    }

    private int chiSoBucket(Object key, int doDai) {
        int hash = key.hashCode();
        hash ^= hash >>> 16;
        return (hash & 0x7fffffff) % doDai;
    }

    @SuppressWarnings("unchecked")
    private void moRong() {
        Node<K, V>[] bucketsCu = buckets;
        buckets = (Node<K, V>[]) new Node<?, ?>[bucketsCu.length * 2];
        for (Node<K, V> bucket : bucketsCu) {
            Node<K, V> node = bucket;
            while (node != null) {
                Node<K, V> tiepTheo = node.next;
                int index = chiSoBucket(node.key, buckets.length);
                node.next = buckets[index];
                buckets[index] = node;
                node = tiepTheo;
            }
        }
    }

    private static final class Node<K, V> {
        private final K key;
        private V value;
        private Node<K, V> next;

        private Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }
}
