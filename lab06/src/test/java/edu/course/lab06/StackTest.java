package edu.course.lab06;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackTest {
    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void stringStackUsesLastInFirstOutOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals("second", stack.peek());
        assertEquals(2, stack.size()); // peek не удаляет.
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void integerStackCanBeReusedAfterEmptying() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);
        int value = stack.pop();
        assertEquals(20, value);
        assertEquals(Integer.valueOf(10), stack.pop());
        stack.push(30);
        assertEquals(Integer.valueOf(30), stack.peek());
        assertEquals(1, stack.size());
    }

    @Test
    void nullIsRejectedWithoutChangingContents() {
        Stack<String> stack = new Stack<>();
        stack.push("cat");
        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals("cat", stack.peek());
    }

    @Test
    void popAndPeekOnEmptyStackThrow() {
        Stack<Integer> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        stack.push(1);
        stack.pop();
        assertThrows(NoSuchElementException.class, () -> stack.pop());
        assertThrows(NoSuchElementException.class, () -> stack.peek());
        assertEquals(0, stack.size());
    }
}
