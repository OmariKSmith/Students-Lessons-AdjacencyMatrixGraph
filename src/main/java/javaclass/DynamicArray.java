package javaclass;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A generic dynamic array that can replace {@link java.util.ArrayList}.
 *
 * <p>Backed by a raw {@code Object[]} that doubles in capacity whenever it
 * fills up, and halves when utilisation drops below 25% to avoid wasting
 * memory after bulk removals.
 *
 * <pre>
 * Complexity
 *   get / set          O(1)
 *   add (end)          O(1) amortized   — occasional O(N) resize
 *   add (index)        O(N)             — shifts elements right
 *   remove (index)     O(N)             — shifts elements left
 *   remove (value)     O(N)             — linear scan + shift
 *   contains / indexOf O(N)
 *   size / isEmpty     O(1)
 *   clear              O(N)             — null out refs for GC
 *   iterator           O(1) per step
 * </pre>
 *
 * @param <T> element type
 */
public class DynamicArray<T> implements Iterable<T> {

    private static final int DEFAULT_CAPACITY = 10;
    private static final double GROW_FACTOR    = 2.0;
    private static final double SHRINK_THRESHOLD = 0.25;

    /** Raw backing store. Elements occupy indices 0..size-1. */
    private Object[] data;

    /** Number of elements currently stored. */
    private int size;

    // ------------------------------------------------------------------ //
    //  Constructors
    // ------------------------------------------------------------------ //

    /** Creates an empty array with default initial capacity (10). */
    public DynamicArray() {
        data = new Object[DEFAULT_CAPACITY];
    }

    /** Creates an empty array with the given initial capacity. */
    public DynamicArray(int initialCapacity) {
        if (initialCapacity < 0)
            throw new IllegalArgumentException("Capacity must be >= 0, got: " + initialCapacity);
        data = new Object[Math.max(1, initialCapacity)];
    }



    /** Returns the number of elements. */
    public int size() { return size; }

    /** Returns true if there are no elements. */
    public boolean isEmpty() { return size == 0; }

    /** Returns the current backing-array capacity (useful for testing). */
    public int capacity() { return data.length; }

    /**
     * Returns the element at {@code index}.
     * @throws IndexOutOfBoundsException if index is out of range
     */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) data[index];
    }

    /**
     * Replaces the element at {@code index} with {@code value}.
     * @throws IndexOutOfBoundsException if index is out of range
     */
    public void set(int index, T value) {
        checkIndex(index);
        data[index] = value;
    }

    // ------------------------------------------------------------------ //
    //  Adding elements
    // ------------------------------------------------------------------ //

    /**
     * Appends {@code value} to the end of the array.
     * Grows the backing array if needed.
     */
    public void add(T value) {
        ensureCapacity(size + 1);
        data[size++] = value;
    }

    /**
     * Inserts {@code value} at {@code index}, shifting all elements
     * from {@code index} onwards one position to the right.
     * @throws IndexOutOfBoundsException if index < 0 or index > size
     */
    public void add(int index, T value) {
        if (index < 0 || index > size)
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = value;
        size++;
    }

    // ------------------------------------------------------------------ //
    //  Removing elements
    // ------------------------------------------------------------------ //

    /**
     * Removes and returns the element at {@code index}, shifting all
     * subsequent elements one position to the left.
     * Shrinks the backing array if utilisation drops below 25%.
     * @throws IndexOutOfBoundsException if index is out of range
     */
    @SuppressWarnings("unchecked")
    public T remove(int index) {
        checkIndex(index);
        T removed = (T) data[index];
        System.arraycopy(data, index + 1, data, index, size - index - 1);
        data[--size] = null;     // null out trailing slot for GC
        maybeShrink();
        return removed;
    }

    /**
     * Removes the first occurrence of {@code value} using {@code equals}.
     * @return true if an element was removed, false if not found
     */
    public boolean remove(T value) {
        int idx = indexOf(value);
        if (idx == -1) return false;
        remove(idx);
        return true;
    }

    /** Removes all elements and resets capacity to default. */
    public void clear() {
        Arrays.fill(data, 0, size, null);  // release object refs for GC
        size = 0;
        data = new Object[DEFAULT_CAPACITY];
    }

    // ------------------------------------------------------------------ //
    //  Search
    // ------------------------------------------------------------------ //

    /**
     * Returns true if the array contains {@code value}.
     * Uses {@code equals} for comparison; handles null safely.
     */
    public boolean contains(T value) { return indexOf(value) != -1; }

    /**
     * Returns the index of the first occurrence of {@code value},
     * or -1 if not present.
     */
    private int indexOf(T value) {
        for (int i = 0; i < size; i++) {
            if (value == null ? data[i] == null : value.equals(data[i]))
                return i;
        }
        return -1;
    }

    /**
     * Returns the index of the last occurrence of {@code value},
     * or -1 if not present.
     */
    public int lastIndexOf(T value) {
        for (int i = size - 1; i >= 0; i--) {
            if (value == null ? data[i] == null : value.equals(data[i]))
                return i;
        }
        return -1;
    }

    // ------------------------------------------------------------------ //
    //  Bulk operations
    // ------------------------------------------------------------------ //

    /**
     * Returns a shallow copy of this array as a new {@code DynamicArray}.
     */
    @SuppressWarnings("unchecked")
    public DynamicArray<T> copy() {
        DynamicArray<T> clone = new DynamicArray<>(size);
        System.arraycopy(data, 0, clone.data, 0, size);
        clone.size = size;
        return clone;
    }

    /**
     * Returns the contents as a plain {@code Object[]}.
     */
    public Object[] toArray() {
        return Arrays.copyOf(data, size);
    }

    // ------------------------------------------------------------------ //
    //  Iterator
    // ------------------------------------------------------------------ //

    /**
     * Returns a fail-fast iterator over elements in insertion order.
     */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() { return cursor < size; }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                return (T) data[cursor++];
            }
        };
    }

    // ------------------------------------------------------------------ //
    //  Capacity management
    // ------------------------------------------------------------------ //

    /**
     * Grows the backing array to at least {@code minCapacity}.
     * Doubles the current capacity each time to amortise cost.
     */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= data.length) return;
        int newCapacity = Math.max(minCapacity, (int)(data.length * GROW_FACTOR));
        data = Arrays.copyOf(data, newCapacity);
    }

    /**
     * Halves the backing array if fewer than 25% of slots are occupied.
     * Never shrinks below the default capacity.
     */
    private void maybeShrink() {
        if (data.length > DEFAULT_CAPACITY && size < data.length * SHRINK_THRESHOLD) {
            int newCapacity = Math.max(DEFAULT_CAPACITY, data.length / 2);
            data = Arrays.copyOf(data, newCapacity);
        }
    }

    // ------------------------------------------------------------------ //
    //  Validation
    // ------------------------------------------------------------------ //

    private void checkIndex(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException(
                "Index " + index + " out of bounds for size " + size);
    }

    // ------------------------------------------------------------------ //
    //  Object overrides
    // ------------------------------------------------------------------ //

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(data[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DynamicArray)) return false;
        DynamicArray<?> other = (DynamicArray<?>) obj;
        if (size != other.size) return false;
        for (int i = 0; i < size; i++) {
            Object a = data[i], b = other.data[i];
            if (!(a == null ? b == null : a.equals(b))) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (int i = 0; i < size; i++) {
            Object e = data[i];
            result = 31 * result + (e == null ? 0 : e.hashCode());
        }
        return result;
    }
}