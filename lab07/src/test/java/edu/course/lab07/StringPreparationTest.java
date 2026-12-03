package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringPreparationTest {
    @Test
    void preparesStringsWithoutChangingInput() {
        List<String> input = new ArrayList<>(
                List.of("java", "", "git", "maven", "api"));
        List<String> original = new ArrayList<>(input);

        List<String> result = StringPreparation.prepare(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, input);
    }
}