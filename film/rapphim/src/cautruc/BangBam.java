package cautruc;

public class BangBam<K, V> {
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node<K, V>[] buckets;
    private int size;

    public BangBam() {
        this(16);
    }

    @SuppressWarnings("unchecked")
    public BangBam(int capacity) {
        int cap = Math.max(1, capacity);
        this.buckets = new Node[cap];
        this.size = 0;
    }

    private void kiemTraKhoa(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key khong duoc null");
        }
    }

    private int hash(K key, int len) {
        return (key.hashCode() & 0x7fffffff) % len;
    }

    public void put(K key, V value) {
        kiemTraKhoa(key);
        if ((double) (size + 1) / buckets.length > 0.75) {
            rehash();
        }
        int h = hash(key, buckets.length);
        Node<K, V> cur = buckets[h];
        while (cur != null) {
            if (cur.key.equals(key)) {
                cur.value = value;
                return;
            }
            cur = cur.next;
        }

        buckets[h] = new Node<>(key, value, buckets[h]);
        size++;
    }

    public V get(K key) {
        kiemTraKhoa(key);
        int h = hash(key, buckets.length);
        Node<K, V> cur = buckets[h];
        while (cur != null) {
            if (cur.key.equals(key)) {
                return cur.value;
            }
            cur = cur.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public V remove(K key) {
        kiemTraKhoa(key);
        int h = hash(key, buckets.length);
        Node<K, V> cur = buckets[h];
        Node<K, V> prev = null;
        while (cur != null) {
            if (cur.key.equals(key)) {
                if (prev == null) {
                    buckets[h] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                size--;
                return cur.value;
            }
            prev = cur;
            cur = cur.next;
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return buckets.length;
    }

    public Object[] values() {
        Object[] result = new Object[size];
        int idx = 0;
        for (int i = 0; i < buckets.length; i++) {
            Node<K, V> cur = buckets[i];
            while (cur != null) {
                result[idx++] = cur.value;
                cur = cur.next;
            }
        }
        return result;
    }

    public int collisionCount() {
        int collisions = 0;
        for (int i = 0; i < buckets.length; i++) {
            Node<K, V> cur = buckets[i];
            int countInBucket = 0;
            while (cur != null) {
                countInBucket++;
                cur = cur.next;
            }
            if (countInBucket > 1) {
                collisions += (countInBucket - 1);
            }
        }
        return collisions;
    }

    @SuppressWarnings("unchecked")
    public void clear() {
        this.buckets = new Node[buckets.length];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        Node<K, V>[] old = buckets;
        buckets = new Node[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Node<K, V> cur = old[i];
            while (cur != null) {
                Node<K, V> next = cur.next;
                int h = hash(cur.key, buckets.length);
                cur.next = buckets[h];
                buckets[h] = cur;
                cur = next;
            }
        }
    }
}