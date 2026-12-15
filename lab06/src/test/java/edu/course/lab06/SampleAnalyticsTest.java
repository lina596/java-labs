package edu.course.lab06;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {
    private final SampleAnalytics analytics = new SampleAnalytics();

    private DataSample sample(String id, String source, int count, SampleStatus status) {
        return new DataSample(id, "cat", source, count, status);
    }

    @Test
    void countsStatusesIncludingAbsentOnes() {
        List<DataSample> input = List.of(
                sample("S-1", "camera-1", 10, SampleStatus.READY),
                sample("S-2", "camera-2", 20, SampleStatus.NEW),
                sample("S-3", "camera-1", 30, SampleStatus.READY));
        Map<SampleStatus, Integer> counts = analytics.countByStatus(input);
        assertEquals(4, counts.size());
        assertEquals(Integer.valueOf(2), counts.get(SampleStatus.READY));
        assertEquals(Integer.valueOf(1), counts.get(SampleStatus.NEW));
        assertEquals(Integer.valueOf(0), counts.get(SampleStatus.PROCESSING));
        assertEquals(Integer.valueOf(0), counts.get(SampleStatus.ERROR));
        assertEquals(List.of(SampleStatus.values()), new ArrayList<>(counts.keySet()));
    }

    @Test
    void sourcesAreUniqueAndKeepFirstEncounterOrder() {
        List<DataSample> input = List.of(
                sample("S-1", "camera-2", 10, SampleStatus.NEW),
                sample("S-2", "camera-1", 10, SampleStatus.NEW),
                sample("S-3", "camera-2", 10, SampleStatus.NEW));
        Set<String> sources = analytics.uniqueSources(input);
        assertEquals(List.of("camera-2", "camera-1"), new ArrayList<>(sources));
    }

    @Test
    void sortsByCountThenIdWithoutMutatingInput() {
        DataSample high = sample("S-3", "camera", Integer.MAX_VALUE, SampleStatus.NEW);
        DataSample second = sample("S-2", "camera", 0, SampleStatus.NEW);
        DataSample first = sample("S-1", "camera", 0, SampleStatus.READY);
        List<DataSample> input = new ArrayList<>(List.of(high, second, first));
        List<DataSample> before = new ArrayList<>(input);

        List<DataSample> sorted = analytics.sortedByFeatureCountAndId(input);

        assertNotSame(input, sorted);
        assertEquals(List.of(first, second, high), sorted);
        assertEquals(before, input);
        sorted.remove(0);
        assertEquals(before, input);
    }

    @Test
    void duplicateObservationsAreCountedAndPreserved() {
        DataSample value = sample("S-1", "camera", 10, SampleStatus.READY);
        List<DataSample> input = List.of(value, value);
        assertEquals(Integer.valueOf(2), analytics.countByStatus(input).get(SampleStatus.READY));
        assertEquals(1, analytics.uniqueSources(input).size());
        assertEquals(input, analytics.sortedByFeatureCountAndId(input));
    }

    @Test
    void emptyInputProducesZeroCountsAndEmptyCollections() {
        Map<SampleStatus, Integer> counts = analytics.countByStatus(List.of());
        for (SampleStatus status : SampleStatus.values()) {
            assertEquals(Integer.valueOf(0), counts.get(status));
        }
        assertTrue(analytics.uniqueSources(List.of()).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(List.of()).isEmpty());
    }

    @Test
    void rejectsNullListAndNullElements() {
        assertThrows(NullPointerException.class, () -> analytics.countByStatus(null));
        assertThrows(NullPointerException.class, () -> analytics.uniqueSources(null));
        assertThrows(NullPointerException.class, () -> analytics.sortedByFeatureCountAndId(null));
        List<DataSample> invalid = Arrays.asList(sample("S-1", "camera", 1, SampleStatus.NEW), null);
        assertThrows(NullPointerException.class, () -> analytics.countByStatus(invalid));
        assertThrows(NullPointerException.class, () -> analytics.uniqueSources(invalid));
        assertThrows(NullPointerException.class, () -> analytics.sortedByFeatureCountAndId(invalid));
    }
}
