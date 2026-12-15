package edu.course.lab07;

import java.util.Objects;

public final class DataSample {
    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public DataSample(String id, String label, String source,
                      int featureCount, SampleStatus status) {
        this.id = requireText(id, "id");
        this.label = requireText(label, "label");
        this.source = requireText(source, "source");
        if (featureCount < 0) {
            throw new IllegalArgumentException("featureCount не может быть отрицательным");
        }
        this.featureCount = featureCount;
        this.status = Objects.requireNonNull(status, "status не должен быть null");
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " не должен быть null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " не должен быть пустым");
        }
        return value;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getSource() { return source; }
    public int getFeatureCount() { return featureCount; }
    public SampleStatus getStatus() { return status; }
}
