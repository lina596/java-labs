package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class DataAnalytics {
    private static final Comparator<DataSample> BY_FEATURE_COUNT_AND_ID = Comparator
            .comparingInt(DataSample::getFeatureCount)
            .thenComparing(DataSample::getId);

    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        Objects.requireNonNull(status, "Статус не должен быть null");
        return checkedStream(samples)
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> normalizedLabels(List<DataSample> samples) {
        return checkedStream(samples)
                .map(DataSample::getLabel)
                .map(label -> label.strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    // В варианте ИИ роль категории для группировки выполняет источник.
    public Map<String, Long> countBySource(List<DataSample> samples) {
        return checkedStream(samples)
                .collect(Collectors.groupingBy(DataSample::getSource,
                        TreeMap::new, Collectors.counting()));
    }

    public Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return checkedStream(samples)
                .max(BY_FEATURE_COUNT_AND_ID);
    }

    public List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        return checkedStream(samples)
                .sorted(BY_FEATURE_COUNT_AND_ID)
                .toList();
    }

    public Map<String, Double> averageFeatureCountBySource(List<DataSample> samples) {
        return checkedStream(samples)
                .collect(Collectors.groupingBy(DataSample::getSource,
                        TreeMap::new, Collectors.averagingInt(DataSample::getFeatureCount)));
    }

    private Stream<DataSample> checkedStream(List<DataSample> samples) {
        Objects.requireNonNull(samples, "Список не должен быть null");
        return samples.stream()
                .map(sample -> Objects.requireNonNull(sample,
                        "Наблюдение не должно быть null"));
    }
}
