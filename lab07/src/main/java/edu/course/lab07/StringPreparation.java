package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class StringPreparation {
    private StringPreparation() {
    }

    public static List<String> prepare(List<String> strings) {
        return strings.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}