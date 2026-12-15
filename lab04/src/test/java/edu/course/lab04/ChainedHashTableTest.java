package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChainedHashTableTest {

    @Test
    void findsValueByEqualKey() {
        ChainedHashTable table = new ChainedHashTable();
        DataSample sample = new DataSample(new double[]{1.0, 2.0});

        table.put(new SampleId("iris", 1), sample);

        assertSame(sample, table.get(new SampleId("iris", 1)));
        assertTrue(table.containsKey(new SampleId("iris", 1)));
        assertEquals(1, table.size());
    }

    @Test
    void equalKeyReplacesValue() {
        ChainedHashTable table = new ChainedHashTable();
        DataSample first = new DataSample(new double[]{1.0});
        DataSample second = new DataSample(new double[]{2.0});

        table.put(new SampleId("iris", 1), first);
        DataSample previous = table.put(new SampleId("iris", 1), second);

        assertSame(first, previous);
        assertSame(second, table.get(new SampleId("iris", 1)));
        assertEquals(1, table.size());
    }

    @Test
    void collisionKeepsDifferentValues() {
        ChainedHashTable table = new ChainedHashTable();
        SampleId firstKey = new SampleId("Aa", 1);
        SampleId secondKey = new SampleId("BB", 1);
        DataSample first = new DataSample(new double[]{1.0});
        DataSample second = new DataSample(new double[]{2.0});

        // Разные ключи, но одинаковые хеш-коды.
        assertNotEquals(firstKey, secondKey);
        assertEquals(firstKey.hashCode(), secondKey.hashCode());

        table.put(firstKey, first);
        table.put(secondKey, second);

        assertSame(first, table.get(new SampleId("Aa", 1)));
        assertSame(second, table.get(new SampleId("BB", 1)));
        assertEquals(2, table.size());
    }

    @Test
    void removesNodesWithoutBreakingChain() {
        // Одна корзина — все записи попадают в одну цепочку.
        ChainedHashTable table = new ChainedHashTable(1);
        SampleId a = new SampleId("iris", 1);
        SampleId b = new SampleId("iris", 2);
        SampleId c = new SampleId("iris", 3);

        DataSample first = new DataSample(new double[]{1.0});
        DataSample second = new DataSample(new double[]{2.0});
        DataSample third = new DataSample(new double[]{3.0});

        table.put(a, first);
        table.put(b, second);
        table.put(c, third); // Цепочка: c → b → a.

        assertSame(second, table.remove(b)); // Удаляем середину.
        assertNull(table.get(b));
        assertSame(first, table.get(a));
        assertSame(third, table.get(c));
        assertEquals(2, table.size());

        assertSame(third, table.remove(c)); // Удаляем голову.
        assertSame(first, table.get(a));

        assertSame(first, table.remove(a)); // Последний узел.
        assertEquals(0, table.size());
        assertFalse(table.containsKey(a));
    }

    @Test
    void missingKeyReturnsNull() {
        ChainedHashTable table = new ChainedHashTable();
        SampleId missing = new SampleId("iris", 100);

        assertNull(table.get(missing));
        assertNull(table.remove(missing));
        assertFalse(table.containsKey(missing));
        assertEquals(0, table.size());
    }
}