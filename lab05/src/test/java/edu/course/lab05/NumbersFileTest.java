package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class NumbersFileTest {
    @TempDir
    Path tempDir;

    @Test
    void readsUtf8Lines() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of("10", "bad", "20"), lines);
    }

    @Test
    void convertsNumbersInOrdinaryLoopAndKeepsValidValues() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        List<Integer> numbers = new ArrayList<>();
        List<String> invalidLines = new ArrayList<>();

        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            try {
                numbers.add(Integer.parseInt(line));
            } catch (NumberFormatException cause) {
                invalidLines.add(line);
            }
        }

        assertEquals(List.of(10, 20), numbers);
        assertEquals(List.of("bad"), invalidLines);
    }

    @Test
    void badNumberThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> Integer.parseInt("bad"));
    }
}
