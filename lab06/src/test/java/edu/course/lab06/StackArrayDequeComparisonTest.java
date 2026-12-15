package edu.course.lab06;

import java.util.ArrayDeque;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackArrayDequeComparisonTest {
    @Test
    void bothStacksGiveSameLifoResults() {
        Stack<String> stack = new Stack<>();
        ArrayDeque<String> deque = new ArrayDeque<>();
        for (String value : new String[] {"cat", "dog", "bird"}) {
            stack.push(value);
            deque.push(value);
            assertEquals(deque.peek(), stack.peek());
            assertEquals(deque.size(), stack.size());
        }
        while (!deque.isEmpty()) {
            assertEquals(deque.pop(), stack.pop());
            assertEquals(deque.size(), stack.size());
        }
        assertTrue(stack.isEmpty());
    }

    @Test
    void documentsEmptyAndNullContracts() {
        Stack<Integer> stack = new Stack<>();
        ArrayDeque<Integer> deque = new ArrayDeque<>();
        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertThrows(NullPointerException.class, () -> deque.push(null));
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> deque.pop());
        // Отличие: peek у ArrayDeque возвращает null, а наш выбрасывает исключение.
        assertNull(deque.peek());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        // Для исключения при просмотре вершины у ArrayDeque есть element().
        assertThrows(NoSuchElementException.class, () -> deque.element());
    }
}
