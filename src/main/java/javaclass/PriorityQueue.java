package javaclass;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class PriorityQueue<T extends Comparable<T>> implements Iterable<T> {

    private Node<T> head = null;
    private int size = 0;   // O(1) size tracking

    private static class Node<T> {
        private T value;
        private Node<T> next;
        public Node(T value) { this.value = value; }
    }


    public PriorityQueue() {  }

    public int size() {
        return size;
    }

    public void add(T value) {
        Node<T> newNode = new Node<>(value);

        // Case 1: empty queue OR new value is smallest → insert at head
        if (head == null || value.compareTo(head.value) < 0) {
            newNode.next = head; //no effect when null
            head = newNode;
            size++;
            return;
        }

        // Case 2: find insertion point (preserve FIFO for equal priorities)
        Node<T> current = head;
        while (current.next != null &&
               current.next.value.compareTo(value) <= 0) {
            current = current.next;
        }

        // Insert newNode after current
        newNode.next = current.next;
        current.next = newNode;
        size++;
    }

    public T remove() {
        if (head == null) {
            throw new NoSuchElementException("Priority queue empty!");
        }

        T val = head.value;
        head = head.next;
        size--;
        return val;
    }

    public T element() {
        if (head == null) {
            throw new NoSuchElementException("Priority queue empty!");
        }
        return head.value;
    }

    public boolean contains(T value) {
        Node<T> current = head;
        while (current != null) {
            if (current.value.equals(value)) return true;
            current = current.next;
        }
        return false;
    }

    // Provided iterator
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            //pointer
            Node<T> current = head;

            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                T val = current.value;
                current = current.next;
                return val;
            }

            public boolean hasNext() {
                return current != null;
            }
        };
    }

    public String toString() {
        StringBuilder builder = new StringBuilder("");
        for (T value : this) {
            builder.append(value).append(" ");
        }
        return builder.toString().trim();
    }
}
