package edu.course.lab04;

import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {
    @Test
    void findsValueByAnotherBookWithSameIsbn() {
        Book first = new Book("123", "Java");
        Book second = new Book("123", "Python");
        HashMap<Book, String> books = new HashMap<>();

        books.put(first, "Первая полка");

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("Первая полка", books.get(second));
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book first = new Book("123", "Java");
        Book second = new Book("456", "Java");

        assertNotEquals(first, second);
    }

    @Test
    void equalityIsReflexiveSymmetricAndTransitive() {
        Book first = new Book("123", "Java");
        Book second = new Book("123", "Python");
        Book third = new Book("123", "Kotlin");

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(second, third);
        assertEquals(first, third);
    }

    @Test
    void nullAndOtherTypeAreNotEqual() {
        Book book = new Book("123", "Java");

        assertFalse(book.equals(null));
        assertFalse(book.equals("123"));
    }
}
