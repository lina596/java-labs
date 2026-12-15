package edu.course.lab06;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class Stack<T> {
    private final ArrayList<T> elements = new ArrayList<>();

    public void push(T value) {
        elements.add(Objects.requireNonNull(value, "null в стеке запрещён"));
    }

    public T pop() {
        checkNotEmpty();
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        checkNotEmpty();
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new NoSuchElementException("Стек пуст");
        }
    }
}
