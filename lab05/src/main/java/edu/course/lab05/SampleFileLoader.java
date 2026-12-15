package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SampleFileLoader {
    private static final String HEADER = "id;label;source;featureCount;status";
    private static final String[] FIELDS = {
        "id", "label", "source", "featureCount", "status"
    };

    public LoadResult load(Path path) {
        Objects.requireNonNull(path, "Путь не должен быть null");
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            
            String header = reader.readLine();
            if (!HEADER.equals(header)) {
                errors.add(new ValidationError(1, "header", "Ожидается заголовок: " + HEADER));
                return new LoadResult(samples, errors);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    parseRow(line, lineNumber, samples, errors);
                }
            }
        } catch (IOException cause) {
            throw new DataLoadingException("Cannot read " + path, cause);
        }
        return new LoadResult(samples, errors);
    }

    private void parseRow(String line, int lineNumber, List<DataSample> samples,
                          List<ValidationError> errors) {
        String[] values;
        try {
            values = splitRow(line);
        } catch (IllegalArgumentException cause) {
            errors.add(new ValidationError(lineNumber, "quotes", cause.getMessage()));
            return;
        }
        if (values.length != FIELDS.length) {
            errors.add(new ValidationError(lineNumber, "columns", "Ожидается 5 полей"));
            return;
        }

        int errorsBefore = errors.size();
        for (int i = 0; i < values.length; i++) {
            values[i] = values[i].strip();
            if (values[i].isEmpty()) {
                errors.add(new ValidationError(lineNumber, FIELDS[i], "Поле не должно быть пустым"));
            }
        }

        int featureCount = 0;
        if (!values[3].isEmpty()) {
            try {
                featureCount = Integer.parseInt(values[3]);
                if (featureCount < 0) {
                    errors.add(new ValidationError(lineNumber, "featureCount",
                            "Количество признаков не может быть отрицательным"));
                }
            } catch (NumberFormatException cause) {
                errors.add(new ValidationError(lineNumber, "featureCount",
                        "Ожидается целое число в диапазоне int"));
            }
        }

        SampleStatus status = null;
        if (!values[4].isEmpty()) {
            try {
                status = SampleStatus.valueOf(values[4]);
            } catch (IllegalArgumentException cause) {
                errors.add(new ValidationError(lineNumber, "status",
                        "Неизвестный статус: " + values[4]));
            }
        }

        if (errors.size() == errorsBefore) {
            samples.add(new DataSample(values[0], values[1], values[2], featureCount, status));
        }
    }

    private String[] splitRow(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        boolean afterClosingQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char symbol = line.charAt(i);
            if (insideQuotes) {
                if (symbol == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                        afterClosingQuote = true;
                    }
                } else {
                    field.append(symbol);
                }
            } else if (symbol == ';') {
                fields.add(field.toString());
                field.setLength(0);
                afterClosingQuote = false;
            } else if (afterClosingQuote) {
                if (!Character.isWhitespace(symbol)) {
                    throw new IllegalArgumentException("Лишний символ после закрывающей кавычки");
                }
            } else if (symbol == '"') {
                if (!field.toString().isBlank()) {
                    throw new IllegalArgumentException("Кавычка внутри поля без кавычек");
                }
                field.setLength(0);
                insideQuotes = true;
            } else {
                field.append(symbol);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Не закрыты двойные кавычки");
        }
        fields.add(field.toString());
        return fields.toArray(new String[0]);
    }
}
