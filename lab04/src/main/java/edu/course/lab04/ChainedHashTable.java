package edu.course.lab04;

import java.util.Objects;

public final class ChainedHashTable {
    private final Node[] buckets;
    private int size;

    private static final class Node {
        private final SampleId key;
        private DataSample value;
        private Node next;

        private Node(SampleId key, DataSample value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    public ChainedHashTable() {
        this(16);
    }

    public ChainedHashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Число корзин должно быть положительным");
        }
        buckets = new Node[capacity];
    }

    private int index(SampleId key) {
        Objects.requireNonNull(key, "Ключ не должен быть null");
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    public DataSample put(SampleId key, DataSample value) {
        int index = index(key);
        Objects.requireNonNull(value, "Значение не должно быть null");
        Node current = buckets[index];
        while (current != null) {
            if (current.key.equals(key)) {
                DataSample previous = current.value;
                current.value = value;
                return previous;
            }
            current = current.next;
        }
        buckets[index] = new Node(key, value, buckets[index]);
        size++;
        return null;
    }

    public DataSample get(SampleId key) {
        Node current = buckets[index(key)];
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public DataSample remove(SampleId key) {
        int index = index(key);
        Node previous = null;
        Node current = buckets[index];
        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(SampleId key) {
        // Значения null запрещены, поэтому отсутствие однозначно.
        return get(key) != null;
    }

    public int size() {
        return size;
    }
}
