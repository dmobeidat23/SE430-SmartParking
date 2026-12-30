package com.smartparking;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.smartparking.model.SpotSize;
import com.smartparking.rules.AccountRules;
import com.smartparking.rules.ReservationRules;
import com.smartparking.rules.RuleException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Demonstration of JUnit 5 features on the parking rules. */
@DisplayName("JUnit 5 features")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JUnitFeaturesTest {
    private static ReservationRules rules;
    private AccountRules accounts;

    @BeforeAll
    static void createSharedRules() {
        rules = new ReservationRules();
    }

    @AfterAll
    static void releaseSharedRules() {
        rules = null;
    }

    @BeforeEach
    void createRules() {
        accounts = new AccountRules();
    }

    @AfterEach
    void releaseRules() {
        accounts = null;
    }

    @Test
    @Order(1)
    @DisplayName("assertEquals and assertNotEquals")
    void testEquality() {
        assertEquals(SpotSize.COMPACT, accounts.classifyVehicle(150));
        assertNotEquals(SpotSize.LARGE, accounts.classifyVehicle(150));
    }

    @DisplayName("Boolean null and same assertions")
    @Test
    @Order(2)
    void testBooleanNullAndSameAssertions() {
        assertTrue(rules.validateDuration(30).startsWith("Duration"));
        assertFalse(rules.validateDuration(30).isEmpty());
        assertNull(null);
        assertNotNull(rules);
        assertSame(SpotSize.LARGE, SpotSize.valueOf("LARGE"));
    }

    @DisplayName("Exceptions")
    @Test
    void testExceptions() {
        RuleException error = assertThrows(RuleException.class, () -> rules.validateDuration(29));
        assertInstanceOf(RuntimeException.class, error);
        assertDoesNotThrow(() -> rules.validateDuration(30));
    }

    @DisplayName("Grouped and collection assertions")
    @Test
    void testGroupedAndCollectionAssertions() {
        assertAll("vehicle classes",
                () -> assertEquals(SpotSize.COMPACT, accounts.classifyVehicle(160)),
                () -> assertEquals(SpotSize.STANDARD, accounts.classifyVehicle(161)),
                () -> assertEquals(SpotSize.LARGE, accounts.classifyVehicle(201)));
        assertArrayEquals(new SpotSize[] {SpotSize.COMPACT, SpotSize.STANDARD, SpotSize.LARGE}, SpotSize.values());
        assertIterableEquals(List.of(1, 2, 3), IntStream.rangeClosed(1, 3).boxed().toList());
    }

    @DisplayName("Time limits")
    @Test
    @Timeout(2)
    void testTimeLimits() {
        assertTimeout(Duration.ofSeconds(1), () -> rules.validateDuration(60));
    }

    @DisplayName("Value source")
    @ParameterizedTest
    @ValueSource(ints = {30, 60, 1440})
    void testValueSource(int minutes) {
        assertEquals("Duration accepted", rules.validateDuration(minutes));
    }

    @DisplayName("CSV source")
    @ParameterizedTest(name = "height {0} is {1}")
    @CsvSource({"100, COMPACT", "180, STANDARD", "250, LARGE"})
    void testCsvSource(int height, SpotSize expected) {
        assertEquals(expected, accounts.classifyVehicle(height), "Failed for height " + height);
    }

    @DisplayName("Null and empty source")
    @ParameterizedTest
    @NullAndEmptySource
    void testNullAndEmptySource(String password) {
        assertThrows(RuleException.class, () -> accounts.checkPasswordPolicy(password));
    }

    @DisplayName("Enum source")
    @ParameterizedTest
    @EnumSource(SpotSize.class)
    void testEnumSource(SpotSize size) {
        assertNotNull(size.name());
    }

    static Stream<Arguments> heights() {
        return Stream.of(Arguments.of(120, SpotSize.COMPACT), Arguments.of(240, SpotSize.LARGE));
    }

    @DisplayName("Method source")
    @ParameterizedTest
    @MethodSource("heights")
    void testMethodSource(int height, SpotSize expected) {
        assertEquals(expected, accounts.classifyVehicle(height));
    }

    @DisplayName("Repeated test")
    @RepeatedTest(3)
    void testRepeated() {
        assertEquals("Duration accepted", rules.validateDuration(90));
    }

    @DisplayName("Dynamic tests")
    @TestFactory
    Stream<DynamicTest> testDynamicTests() {
        return Stream.of(30, 1440).map(m -> dynamicTest(m + " minutes",
                () -> assertDoesNotThrow(() -> rules.validateDuration(m))));
    }

    @DisplayName("Temporary directory")
    @Test
    void testTemporaryDirectory(@TempDir Path folder) throws IOException {
        Path file = Files.writeString(folder.resolve("plate.txt"), "12-34567");
        assertEquals("12-34567", Files.readString(file));
    }

    @DisplayName("Assumption (conditional test)")
    @Test
    @Tag("assumption")
    void testAssumption() {
        assumeTrue(Runtime.version().feature() >= 17);
        assertEquals("Duration accepted", rules.validateDuration(45));
    }

    @DisplayName("Conditional execution")
    @Test
    @EnabledOnOs({OS.WINDOWS, OS.LINUX, OS.MAC})
    void testConditionalExecution() {
        assertNotNull(System.getProperty("os.name"));
    }

    @DisplayName("Online payment")
    @Test
    @Disabled("Demonstrates @Disabled: online payment is out of scope")
    void testOnlinePayment() {
        assertTrue(true);
    }

    @Nested
    @DisplayName("Nested group: check-in window")
    class CheckInWindow {
        @DisplayName("Opens fifteen minutes early")
        @Test
        void testOpensFifteenMinutesEarly() {
            assertEquals("Checked in",
                    rules.checkIn(com.smartparking.model.ReservationStatus.CONFIRMED, -15));
        }
    }
}
