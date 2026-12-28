package com.smartparking.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.smartparking.model.TimeSlot;
import com.smartparking.rules.AccountRules;
import com.smartparking.rules.RuleException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/**
 * Base class of the table tests. Every case is executed, its actual output is written to
 * target/test-tables.tsv, and then compared with the expected output.
 */
public abstract class TableTest {
    protected static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final Path RESULTS = Path.of(System.getProperty("tables.file", "target/test-tables.tsv"));

    static {
        try {
            if (RESULTS.getParent() != null) {
                Files.createDirectories(RESULTS.getParent());
            }
            Files.deleteIfExists(RESULTS);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    protected void verify(String id, String condition, String input, String expected, Supplier<Object> action) {
        String actual;
        try {
            actual = String.valueOf(action.get());
        } catch (RuleException e) {
            actual = "Error: " + e.getMessage();
        }
        record(id, condition, input, actual, expected, actual.equals(expected) ? "Pass" : "Fail");
        assertEquals(expected, actual, id + " failed for " + input);
    }

    private static void record(String... cells) {
        try {
            Files.writeString(RESULTS, String.join("\t", cells) + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    protected static String q(String text) {
        return text == null ? "null" : "\"" + text + "\"";
    }

    protected static String show(AccountRules.LoginOutcome outcome) {
        return outcome.message() + " (failed attempts = " + outcome.failedAttempts() + ")";
    }

    /** "10:00-11:00" on the test day. */
    protected static TimeSlot slot(String text) {
        String[] times = text.split("-");
        return new TimeSlot(LocalDateTime.parse("2026-12-01T" + times[0]), LocalDateTime.parse("2026-12-01T" + times[1]));
    }

    protected static List<TimeSlot> slots(String text) {
        if (text.equals("none")) {
            return List.of();
        }
        return Arrays.stream(text.split(";")).map(TableTest::slot).toList();
    }
}
