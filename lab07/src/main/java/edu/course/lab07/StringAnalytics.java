package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class StringAnalytics {
    public List<String> uppercaseNonEmptySorted(List<String> values) {
        Objects.requireNonNull(values, "Список не должен быть null");
        return values.stream()
                .map(value -> Objects.requireNonNull(value, "Строка не должна быть null"))
                .filter(value -> !value.isEmpty())
                .map(value -> value.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
