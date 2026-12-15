package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {
    @Test
    void newRegistryIsEmpty() {
        SampleRegistry registry = new SampleRegistry();

        assertEquals(0, registry.size());
        assertNull(registry.get(new SampleId("iris", 1)));
        assertFalse(registry.containsKey(new SampleId("iris", 1)));
    }

    @Test
    void findsSampleByAnotherEqualKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId first = new SampleId("iris", 1);
        SampleId second = new SampleId("iris", 1);
        DataSample sample = new DataSample(new double[] {5.1, 3.5});

        assertNull(registry.put(first, sample));

        assertNotSame(first, second);
        assertSame(sample, registry.get(second));
        assertTrue(registry.containsKey(second));
        assertEquals(1, registry.size());
    }

    @Test
    void equalKeyReplacesValueWithoutIncreasingSize() {
        SampleRegistry registry = new SampleRegistry();
        DataSample first = new DataSample(new double[] {1.0});
        DataSample second = new DataSample(new double[] {2.0});
        registry.put(new SampleId("iris", 1), first);

        DataSample previous = registry.put(new SampleId("iris", 1), second);

        assertSame(first, previous);
        assertSame(second, registry.get(new SampleId("iris", 1)));
        assertEquals(1, registry.size());
    }

    @Test
    void removesValueByEqualKey() {
        SampleRegistry registry = new SampleRegistry();
        DataSample sample = new DataSample(new double[] {1.0});
        registry.put(new SampleId("iris", 1), sample);

        assertSame(sample, registry.remove(new SampleId("iris", 1)));
        assertNull(registry.get(new SampleId("iris", 1)));
        assertFalse(registry.containsKey(new SampleId("iris", 1)));
        assertEquals(0, registry.size());
    }

    @Test
    void removingMissingKeyDoesNotChangeRegistry() {
        SampleRegistry registry = new SampleRegistry();
        DataSample sample = new DataSample(new double[] {1.0});
        registry.put(new SampleId("iris", 1), sample);

        assertNull(registry.remove(new SampleId("iris", 2)));
        assertEquals(1, registry.size());
        assertSame(sample, registry.get(new SampleId("iris", 1)));
    }

    @Test
    void collidingUnequalKeysKeepSeparateValues() {
        // У строк "Aa" и "BB" одинаковый String.hashCode().
        // При одинаковом номере совпадут и хеши SampleId.
        SampleId firstId = new SampleId("Aa", 1);
        SampleId secondId = new SampleId("BB", 1);
        DataSample first = new DataSample(new double[] {1.0});
        DataSample second = new DataSample(new double[] {2.0});
        SampleRegistry registry = new SampleRegistry();

        assertNotEquals(firstId, secondId);
        assertEquals(firstId.hashCode(), secondId.hashCode());

        registry.put(firstId, first);
        registry.put(secondId, second);

        assertEquals(2, registry.size());
        assertSame(first, registry.get(new SampleId("Aa", 1)));
        assertSame(second, registry.get(new SampleId("BB", 1)));
        assertSame(first, registry.remove(new SampleId("Aa", 1)));
        assertSame(second, registry.get(new SampleId("BB", 1)));
        assertEquals(1, registry.size());
    }

    @Test
    void rejectsNullKeysAndValues() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("iris", 1);
        DataSample sample = new DataSample(new double[] {1.0});

        assertThrows(NullPointerException.class, () -> registry.put(null, sample));
        assertThrows(NullPointerException.class, () -> registry.put(id, null));
        assertThrows(NullPointerException.class, () -> registry.get(null));
        assertThrows(NullPointerException.class, () -> registry.remove(null));
        assertThrows(NullPointerException.class, () -> registry.containsKey(null));
        assertEquals(0, registry.size());
    }
}
