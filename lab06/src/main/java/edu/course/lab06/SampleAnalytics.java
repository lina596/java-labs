package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class SampleAnalytics {
    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Objects.requireNonNull(samples, "Список не должен быть null");
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (SampleStatus status : SampleStatus.values()) {
            counts.put(status, 0);
        }
        for (DataSample sample : samples) {
            Objects.requireNonNull(sample, "Наблюдение не должно быть null");
            SampleStatus status = sample.getStatus();
            counts.put(status, counts.get(status) + 1);
        }
        return counts;
    }

    public Set<String> uniqueSources(List<DataSample> samples) {
        Objects.requireNonNull(samples, "Список не должен быть null");
        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            Objects.requireNonNull(sample, "Наблюдение не должно быть null");
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        Objects.requireNonNull(samples, "Список не должен быть null");
        List<DataSample> sorted = new ArrayList<>();
        for (DataSample sample : samples) {
            sorted.add(Objects.requireNonNull(sample, "Наблюдение не должно быть null"));
        }
        Comparator<DataSample> order = Comparator
                .comparingInt(DataSample::getFeatureCount)
                .thenComparing(DataSample::getId);
        sorted.sort(order);
        return sorted;
    }
}
