package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleIdTest {
    @Test
    void sameDatasetAndNumberGiveEqualKeysAndHashes() {
        SampleId first = new SampleId("iris", 1);
        SampleId second = new SampleId("iris", 1);

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void eachFieldParticipatesInEquality() {
        SampleId id = new SampleId("iris", 1);

        assertNotEquals(id, new SampleId("wine", 1));
        assertNotEquals(id, new SampleId("iris", 2));
    }

    @Test
    void equalityIsReflexiveSymmetricAndTransitive() {
        SampleId first = new SampleId("iris", 1);
        SampleId second = new SampleId("iris", 1);
        SampleId third = new SampleId("iris", 1);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(second, third);
        assertEquals(first, third);
    }

    @Test
    void nullAndOtherTypeAreNotEqual() {
        SampleId id = new SampleId("iris", 1);

        assertFalse(id.equals(null));
        assertFalse(id.equals("iris"));
    }
}
