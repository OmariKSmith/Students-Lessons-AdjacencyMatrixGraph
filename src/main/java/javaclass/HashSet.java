package javaclass;

import java.util.Iterator;

/**
 * Hash-table backed Set with no dependency on {@code java.util}.
 *
 * <p>Each element appears at most once. Insertion order is not guaranteed.
 * {@code null} is a valid element (hashed to bucket 0).
 *
 * <p>Backed by an array of singly-linked chains (separate chaining).
 * Resizes by doubling when the load factor exceeds 0.75.
 * Bucket count is always a power of two so indexing uses a fast
 * bitwise AND instead of modulo.
 *
 * <pre>
 * Complexity
 *   add / remove / contains   O(1) average,  O(N) worst (all collide)
 *   size / isEmpty             O(1)
 *   clear                      O(capacity)
 *   iterator                   O(capacity + N) full traversal
 *   union / intersection /
 *   difference / isSubsetOf    O(N) — iterate this set, probe other
 * </pre>
 *
 * @param <T> element type — no Comparable bound required
 */
public class HashSet<T> implements Iterable<T> {

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    private static final int    DEFAULT_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR  = 0.75;
    private static final int    GROW_FACTOR      = 2;

    // ------------------------------------------------------------------ //
    //  Internal node — one entry in a bucket chain
    // ------------------------------------------------------------------ //

    private static class Node<T> {
        final T value;
        Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next  = next;
        }
    }

    // ------------------------------------------------------------------ //
    //  Fields
    // ------------------------------------------------------------------ //

    /** Bucket array — length is always a power of two. */
    @SuppressWarnings("unchecked")
    private Node<T>[] buckets = new Node[DEFAULT_CAPACITY];

    private int size = 0;

    // ------------------------------------------------------------------ //
    //  Constructors
    // ------------------------------------------------------------------ //

    /** Creates an empty set with default initial capacity (16). */
    public HashSet() {}

    /** Creates an empty set with the given initial capacity. */
    @SuppressWarnings("unchecked")
    public HashSet(int initialCapacity) {
        if (initialCapacity < 1)
            throw new IllegalArgumentException("Capacity must be >= 1");
        buckets = new Node[nextPowerOfTwo(initialCapacity)];
    }

    // ------------------------------------------------------------------ //
    //  Core operations
    // ------------------------------------------------------------------ //

    /**
     * Adds {@code value} to the set.
     * @return true if added; false if already present
     */
    public boolean add(T value) {
        int idx = bucketIndex(value);
        for (Node<T> n = buckets[idx]; n != null; n = n.next)
            if (eq(n.value, value)) return false;

        buckets[idx] = new Node<>(value, buckets[idx]);
        size++;
        if ((double) size / buckets.length > MAX_LOAD_FACTOR) resize();
        return true;
    }

    /**
     * Removes {@code value} from the set.
     * @return true if removed; false if not present
     */
    public boolean remove(T value) {
        int idx = bucketIndex(value);
        Node<T> prev = null;
        Node<T> curr = buckets[idx];
        while (curr != null) {
            if (eq(curr.value, value)) {
                if (prev == null) buckets[idx] = curr.next;
                else  prev.next = curr.next;
                size--;
                return true;
            }
            prev = curr; curr = curr.next;
        }
        return false;
    }

    /**
     * Returns true if the set contains {@code value}.
     */
    public boolean contains(T value) {
        for (Node<T> n = buckets[bucketIndex(value)]; n != null; n = n.next)
            if (eq(n.value, value)) return true;
        return false;
    }

    /** Returns the number of elements. */
    public int size() { return size; }

    /** Returns true if the set contains no elements. */
    public boolean isEmpty() { return size == 0; }

    /** Removes all elements and resets to default capacity. */
    @SuppressWarnings("unchecked")
    public void clear() {
        buckets = new Node[DEFAULT_CAPACITY];
        size    = 0;
    }

    /** Returns the current bucket-array length — useful for testing. */
    public int capacity() { return buckets.length; }

    // ------------------------------------------------------------------ //
    //  Set operations
    // ------------------------------------------------------------------ //

    /** Returns a new set containing all elements in this set OR other. */
    public HashSet<T> union(HashSet<T> other) {
        HashSet<T> result = new HashSet<>(size + other.size);
        for (Iterator<T> it = iterator(); it.hasNext();) result.add(it.next());
        for (Iterator<T> it = other.iterator(); it.hasNext();) result.add(it.next());
        return result;
    }

    /** Returns a new set containing only elements present in BOTH sets. */
    public HashSet<T> intersection(HashSet<T> other) {
        HashSet<T> result = new HashSet<>();
        for (Iterator<T> it = iterator(); it.hasNext();) {
            T v = it.next();
            if (other.contains(v)) result.add(v);
        }
        return result;
    }

    /** Returns a new set containing elements in this set that are NOT in other. */
    public HashSet<T> difference(HashSet<T> other) {
        HashSet<T> result = new HashSet<>();
        for (Iterator<T> it = iterator(); it.hasNext();) {
            T v = it.next();
            if (!other.contains(v)) result.add(v);
        }
        return result;
    }

    /** Returns true if every element of this set is also in other. */
    public boolean isSubsetOf(HashSet<T> other) {
        for (Iterator<T> it = iterator(); it.hasNext();)
            if (!other.contains(it.next())) return false;
        return true;
    }

    // ------------------------------------------------------------------ //
    //  Iterator — no java.util.Iterator dependency
    // ------------------------------------------------------------------ //

    /**
     * Returns a {@link Iterator} over all elements in unspecified order.
     * The iterator is a custom interface defined in this package — no
     * {@code java.util.Iterator} required.
     */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int     bucketIdx = 0;
            private Node<T> current   = null;
            { advance(); }

            @Override public boolean hasNext() { return current != null; }

            @Override
            public T next() {
                if (!hasNext()) throw new IllegalArgumentException();
                T value = current.value;
                current = current.next;
                if (current == null) { bucketIdx++; advance(); }
                return value;
            }

            private void advance() {
                while (bucketIdx < buckets.length && buckets[bucketIdx] == null)
                    bucketIdx++;
                if (bucketIdx < buckets.length)
                    current = buckets[bucketIdx];
            }
        };
    }

    // ------------------------------------------------------------------ //
    //  Object overrides
    // ------------------------------------------------------------------ //

    @Override
    public String toString() {
        if (size == 0) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Iterator<T> it = iterator(); it.hasNext();) {
            if (!first) sb.append(", ");
            sb.append(it.next());
            first = false;
        }
        return sb.append("}").toString();
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof HashSet)) return false;
        HashSet<T> other = (HashSet<T>) obj;
        if (size != other.size) return false;
        for (Iterator<T> it = iterator(); it.hasNext();)
            if (!other.contains(it.next())) return false;
        return true;
    }

    @Override
    public int hashCode() {
        int result = 0;
        for (Iterator<T> it = iterator(); it.hasNext();) {
            T v = it.next();
            result += (v == null ? 0 : v.hashCode());
        }
        return result;
    }

    // ------------------------------------------------------------------ //
    //  Private helpers
    // ------------------------------------------------------------------ //

    /**
     * Maps a value to a bucket index.
     * Null maps to bucket 0. Uses bit-spreading then AND-masking because
     * capacity is always a power of two.
     */
    private int bucketIndex(T value) {
        if (value == null) return 0;
        int h = value.hashCode();
        h ^= (h >>> 16);                        // spread high bits into low bits
        return h & (buckets.length - 1);        // fast modulo — power-of-two length
    }

    /** Null-safe equality using equals(). */
    private boolean eq(T a, T b) {
        return a == null ? b == null : a.equals(b);
    }

    /**
     * Doubles the bucket array and rehashes all entries.
     * Called when load factor exceeds MAX_LOAD_FACTOR.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<T>[] old = buckets;
        buckets = new Node[old.length * GROW_FACTOR];
        for (Node<T> head : old) {
            Node<T> node = head;
            while (node != null) {
                Node<T> next    = node.next;
                int idx = bucketIndex(node.value);
                node.next = buckets[idx];
                buckets[idx] = node;
                node            = next;
            }
        }
    }

    /** Returns the smallest power of two >= n. */
    private int nextPowerOfTwo(int n) {
        int p = 1;
        while (p < n) p <<= 1;
        return p;
    }
}