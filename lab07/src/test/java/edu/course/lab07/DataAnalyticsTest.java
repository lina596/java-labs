package edu.course.lab07;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();

    private DataSample sample(String id, String label, String source,
                              int count, SampleStatus status) {
        return new DataSample(id, label, source, count, status);
    }

    @Test
    void emptyListProducesEmptyResults() {
        List<DataSample> empty = List.of();
        assertTrue(analytics.filterByStatus(empty, SampleStatus.READY).isEmpty());
        assertTrue(analytics.normalizedLabels(empty).isEmpty());
        assertTrue(analytics.countBySource(empty).isEmpty());
        assertTrue(analytics.maxByFeatureCount(empty).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(empty).isEmpty());
        assertTrue(analytics.averageFeatureCountBySource(empty).isEmpty());
    }

    @Test
    void handlesSingleElement() {
        DataSample item = sample("S-1", " CAT ", "camera", 128, SampleStatus.READY);
        List<DataSample> input = List.of(item);
        assertEquals(input, analytics.filterByStatus(input, SampleStatus.READY));
        assertEquals(List.of("cat"), analytics.normalizedLabels(input));
        assertEquals(Map.of("camera", 1L), analytics.countBySource(input));
        assertSame(item, analytics.maxByFeatureCount(input).orElseThrow());
        assertEquals(input, analytics.sortedByFeatureCountAndId(input));
        assertEquals(Map.of("camera", 128.0), analytics.averageFeatureCountBySource(input));
    }

    @Test
    void filtersSeveralStatusesKeepingEncounterOrder() {
        DataSample first = sample("S-3", "cat", "a", 30, SampleStatus.READY);
        DataSample second = sample("S-1", "dog", "b", 10, SampleStatus.NEW);
        DataSample third = sample("S-2", "bird", "a", 20, SampleStatus.READY);
        List<DataSample> input = List.of(first, second, third);
        assertEquals(List.of(first, third), analytics.filterByStatus(input, SampleStatus.READY));
        assertTrue(analytics.filterByStatus(input, SampleStatus.ERROR).isEmpty());
    }

    @Test
    void normalizesUnicodeLabelsSortsAndKeepsDuplicates() {
        List<DataSample> input = List.of(
                sample("S-1", " КОТ ", "a", 1, SampleStatus.NEW),
                sample("S-2", " DOG ", "a", 2, SampleStatus.NEW),
                sample("S-3", "Cat", "a", 3, SampleStatus.NEW),
                sample("S-4", " cat ", "a", 4, SampleStatus.NEW));
        assertEquals(List.of("cat", "cat", "dog", "кот"), analytics.normalizedLabels(input));
    }

    @Test
    void groupsBySourceAndOrdersKeysAlphabetically() {
        List<DataSample> input = List.of(
                sample("S-1", "cat", "camera-b", 1, SampleStatus.NEW),
                sample("S-2", "dog", "camera-a", 2, SampleStatus.READY),
                sample("S-3", "bird", "camera-b", 3, SampleStatus.ERROR));
        Map<String, Long> counts = analytics.countBySource(input);
        assertEquals(Map.of("camera-a", 1L, "camera-b", 2L), counts);
        assertEquals(List.of("camera-a", "camera-b"), new ArrayList<>(counts.keySet()));
    }

    @Test
    void findsMaximumAndReturnsOriginalObject() {
        DataSample small = sample("S-1", "cat", "a", 0, SampleStatus.NEW);
        DataSample large = sample("S-2", "dog", "a", Integer.MAX_VALUE, SampleStatus.READY);
        Optional<DataSample> maximum = analytics.maxByFeatureCount(List.of(large, small));
        assertTrue(maximum.isPresent());
        assertSame(large, maximum.orElseThrow());
    }

    @Test
    void maximumTieIsResolvedByLargestLexicographicId() {
        DataSample first = sample("S-1", "cat", "a", 10, SampleStatus.NEW);
        DataSample second = sample("S-2", "dog", "a", 10, SampleStatus.READY);
        assertSame(second, analytics.maxByFeatureCount(List.of(second, first)).orElseThrow());
        assertSame(second, analytics.maxByFeatureCount(List.of(first, second)).orElseThrow());
    }

    @Test
    void sortsByCountThenIdAndKeepsEqualKeysStable() {
        DataSample high = sample("S-3", "cat", "a", Integer.MAX_VALUE, SampleStatus.NEW);
        DataSample second = sample("S-2", "dog", "a", 10, SampleStatus.NEW);
        DataSample first = sample("S-1", "bird", "a", 10, SampleStatus.NEW);
        DataSample equalKeys = sample("S-1", "fish", "b", 10, SampleStatus.READY);
        assertEquals(List.of(first, equalKeys, second, high),
                analytics.sortedByFeatureCountAndId(List.of(high, second, first, equalKeys)));
    }

    @Test
    void averagesFeatureCountBySource() {
        List<DataSample> input = List.of(
                sample("S-1", "cat", "b", 10, SampleStatus.NEW),
                sample("S-2", "dog", "a", 0, SampleStatus.READY),
                sample("S-3", "bird", "b", 15, SampleStatus.READY));
        Map<String, Double> averages = analytics.averageFeatureCountBySource(input);
        assertEquals(12.5, averages.get("b"), 1e-9);
        assertEquals(0.0, averages.get("a"), 1e-9);
        assertEquals(List.of("a", "b"), new ArrayList<>(averages.keySet()));
    }

    @Test
    void allOperationsLeaveMutableInputAndObjectsUnchanged() {
        DataSample first = sample("S-2", " CAT ", "b", 20, SampleStatus.READY);
        DataSample second = sample("S-1", "Dog", "a", 10, SampleStatus.NEW);
        List<DataSample> input = new ArrayList<>(List.of(first, second));
        List<DataSample> before = new ArrayList<>(input);
        analytics.filterByStatus(input, SampleStatus.READY);
        analytics.normalizedLabels(input);
        analytics.countBySource(input);
        analytics.maxByFeatureCount(input);
        List<DataSample> sorted = analytics.sortedByFeatureCountAndId(input);
        analytics.averageFeatureCountBySource(input);
        assertEquals(before, input);
        assertNotSame(input, sorted);
        assertEquals(" CAT ", first.getLabel());
        assertEquals("Dog", second.getLabel());
        assertEquals("b", first.getSource());
        assertEquals(20, first.getFeatureCount());
        assertEquals(SampleStatus.READY, first.getStatus());
    }

    @Test
    void rejectsNullInputsAndElements() {
        assertThrows(NullPointerException.class, () -> analytics.filterByStatus(null, SampleStatus.NEW));
        assertThrows(NullPointerException.class, () -> analytics.normalizedLabels(null));
        assertThrows(NullPointerException.class, () -> analytics.countBySource(null));
        assertThrows(NullPointerException.class, () -> analytics.maxByFeatureCount(null));
        assertThrows(NullPointerException.class, () -> analytics.sortedByFeatureCountAndId(null));
        assertThrows(NullPointerException.class, () -> analytics.averageFeatureCountBySource(null));
        assertThrows(NullPointerException.class, () -> analytics.filterByStatus(List.of(), null));
        List<DataSample> invalid = Arrays.asList((DataSample) null);
        assertThrows(NullPointerException.class, () -> analytics.filterByStatus(invalid, SampleStatus.NEW));
        assertThrows(NullPointerException.class, () -> analytics.normalizedLabels(invalid));
        assertThrows(NullPointerException.class, () -> analytics.countBySource(invalid));
        assertThrows(NullPointerException.class, () -> analytics.maxByFeatureCount(invalid));
        assertThrows(NullPointerException.class, () -> analytics.sortedByFeatureCountAndId(invalid));
        assertThrows(NullPointerException.class, () -> analytics.averageFeatureCountBySource(invalid));
    }
}
