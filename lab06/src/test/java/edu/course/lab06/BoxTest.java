package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoxTest {
    @Test
    void storesAndChangesString() {
        Box<String> box = new Box<>("cat");
        String value = box.get(); // Приведение к String не требуется.
        assertEquals("cat", value);
        box.set("dog");
        assertEquals("dog", box.get());
        // box.set(42); // Не компилируется: Box<String> не принимает Integer.
    }

    @Test
    void storesAndChangesInteger() {
        Box<Integer> box = new Box<>(10);
        int value = box.get(); // Integer автоматически распаковывается в int.
        assertEquals(10, value);
        box.set(20);
        assertEquals(Integer.valueOf(20), box.get());
    }
}
