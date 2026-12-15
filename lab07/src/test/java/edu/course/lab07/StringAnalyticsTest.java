package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StringAnalyticsTest {
    private final StringAnalytics analytics = new StringAnalytics();

    @Test
    void preparesStringsWithoutChangingMutableInput() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> before = new ArrayList<>(input);

        List<String> result = analytics.uppercaseNonEmptySorted(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(before, input);
        assertNotSame(input, result);
    }

    @Test
    void handlesEmptyInput() {
        assertEquals(List.of(), analytics.uppercaseNonEmptySorted(List.of()));
    }

    @Test
    void preservesDuplicatesAndUsesAlphabetForEqualLengths() {
        assertEquals(List.of("API", "API", "GIT"),
                analytics.uppercaseNonEmptySorted(List.of("git", "api", "api")));
    }
}
