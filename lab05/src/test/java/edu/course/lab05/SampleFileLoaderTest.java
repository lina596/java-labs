package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {
    private static final String HEADER = "id;label;source;featureCount;status";
    private final SampleFileLoader loader = new SampleFileLoader();

    @TempDir
    Path tempDir;

    private Path writeFile(String... lines) throws IOException {
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }

    private void assertError(LoadResult result, int lineNumber, String field) {
        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(lineNumber, error.getLineNumber());
        assertEquals(field, error.getField());
        assertFalse(error.getMessage().isBlank());
    }

    @Test
    void loadsCorrectFile() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;0;NEW"));

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getSamples().size());
        DataSample sample = result.getSamples().get(0);
        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
        assertEquals(0, result.getSamples().get(1).getFeatureCount());
    }

    @Test
    void preservesUnicode() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;кошка 🐈;камера-один;128;READY"));

        assertTrue(result.getErrors().isEmpty());
        assertEquals("кошка 🐈", result.getSamples().get(0).getLabel());
        assertEquals("камера-один", result.getSamples().get(0).getSource());
    }

    @Test
    void reportsEmptyField() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;   ;camera-1;128;READY")), 2, "label");
    }

    @Test
    void preservesAndReportsEmptyLastField() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;128;")), 2, "status");
    }

    @Test
    void reportsInvalidNumber() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;bad;READY")), 2, "featureCount");
    }

    @Test
    void reportsOverflowingNumber() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;9999999999999;READY")), 2, "featureCount");
    }

    @Test
    void rejectsNegativeFeatureCount() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;-1;READY")), 2, "featureCount");
    }

    @Test
    void reportsUnknownStatus() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;128;UNKNOWN")), 2, "status");
    }

    @Test
    void reportsTooFewColumns() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;128;READY")), 2, "columns");
    }

    @Test
    void reportsTooManyColumns() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;cat;extra;camera-1;128;READY")), 2, "columns");
    }

    @Test
    void continuesAfterBadRowsAndCountsPhysicalLines() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;cat;camera-1;128;READY",
                "", "   ",
                "S-102;dog;camera-2;bad;NEW",
                "S-103;bird;camera-3;64;UNKNOWN",
                "S-104;fish;camera-4;32;PROCESSING"));

        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("S-104", result.getSamples().get(1).getId());
        assertEquals(2, result.getErrors().size());
        assertEquals(5, result.getErrors().get(0).getLineNumber());
        assertEquals("featureCount", result.getErrors().get(0).getField());
        assertEquals(6, result.getErrors().get(1).getLineNumber());
        assertEquals("status", result.getErrors().get(1).getField());
    }

    @Test
    void reportsMultipleFieldErrorsInOneRow() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;;camera-1;bad;UNKNOWN"));

        assertTrue(result.getSamples().isEmpty());
        assertEquals(3, result.getErrors().size());
        assertEquals("label", result.getErrors().get(0).getField());
        assertEquals("featureCount", result.getErrors().get(1).getField());
        assertEquals("status", result.getErrors().get(2).getField());
    }

    @Test
    void checksHeaderBeforeParsingRows() throws IOException {
        assertError(loader.load(writeFile("wrong;header",
                "S-101;cat;camera-1;128;READY")), 1, "header");
    }

    @Test
    void emptyFileHasHeaderError() throws IOException {
        assertError(loader.load(writeFile()), 1, "header");
    }

    @Test
    void headerOnlyIsValidEmptyDataset() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER));

        assertTrue(result.getSamples().isEmpty());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void missingFilePreservesIoCause() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(missing));

        assertInstanceOf(java.nio.file.NoSuchFileException.class, error.getCause());
        assertTrue(error.getMessage().contains(missing.toString()));
    }

    @Test
    void directoryInsteadOfFileIsSourceError() {
        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(tempDir));

        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void malformedUtf8IsSourceError() throws IOException {
        Path file = tempDir.resolve("invalid-utf8.txt");
        Files.write(file, new byte[] {(byte) 0xc3, 0x28});

        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(file));

        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void readsDelimiterInsideQuotedField() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;\"кот; домашний\";camera-1;128;READY"));

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());
        assertEquals("кот; домашний", result.getSamples().get(0).getLabel());
        assertEquals("camera-1", result.getSamples().get(0).getSource());
    }

    @Test
    void readsAllQuotedFieldsAndEscapedQuote() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "\"S-101\";\"кот \"\"Барсик\"\"\";\"камера;1\";\"128\";\"READY\""));

        assertTrue(result.getErrors().isEmpty());
        DataSample sample = result.getSamples().get(0);
        assertEquals("S-101", sample.getId());
        assertEquals("кот \"Барсик\"", sample.getLabel());
        assertEquals("камера;1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void acceptsWhitespaceAroundQuotedField() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;  \"cat;dog\"  ;camera-1;128;READY"));

        assertTrue(result.getErrors().isEmpty());
        assertEquals("cat;dog", result.getSamples().get(0).getLabel());
    }

    @Test
    void emptyQuotedFieldIsValidationError() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;\"\";camera-1;128;READY")), 2, "label");
    }

    @Test
    void unclosedQuoteDoesNotConsumeFollowingRows() throws IOException {
        LoadResult result = loader.load(writeFile(HEADER,
                "S-101;\"cat;camera-1;128;READY",
                "S-102;dog;camera-2;64;NEW"));

        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("quotes", result.getErrors().get(0).getField());
        assertEquals(1, result.getSamples().size());
        assertEquals("S-102", result.getSamples().get(0).getId());
    }

    @Test
    void rejectsTextAfterClosingQuote() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;\"cat\"oops;camera-1;128;READY")), 2, "quotes");
    }

    @Test
    void rejectsQuoteInUnquotedField() throws IOException {
        assertError(loader.load(writeFile(HEADER,
                "S-101;ca\"t;camera-1;128;READY")), 2, "quotes");
    }
}
