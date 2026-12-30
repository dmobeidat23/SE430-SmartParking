package com.smartparking.rules;

import com.smartparking.model.Role;
import com.smartparking.support.TableTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** White-box tests: statement and branch coverage. */
@DisplayName("Administration rules - white-box tests")
class AdminWhiteBoxTest extends TableTest {
    private final AdminRules admin = new AdminRules();

    @DisplayName("R16 Add Parking Spot - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R16-SC-001 | All statements | ADMIN | 2 | 7 | false | 5 | 20 | F2-07
            R16-SC-002 | Rule violation statement | CUSTOMER | 2 | 7 | false | 5 | 20 | Error: Administrator permission required
            """)
    void addParkingSpotStatementCoverage(String id, String condition, Role role, int floor, int number, boolean exists, int onFloor, int capacity, String expected) {
        String input = "role=" + role + ", floor=" + floor + ", number=" + number + ", exists=" + exists + ", spotsOnFloor=" + onFloor + ", capacity=" + capacity;
        verify(id, condition, input, expected, () -> admin.addSpot(role, floor, number, exists, onFloor, capacity));
    }

    @DisplayName("R16 Add Parking Spot - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R16-BC-001 | actor is ADMIN false | CUSTOMER | 2 | 7 | false | 5 | 20 | Error: Administrator permission required
            R16-BC-002 | floor >= 1 false | ADMIN | 0 | 7 | false | 5 | 20 | Error: Floor must be 1-5
            R16-BC-003 | floor <= 5 false | ADMIN | 6 | 7 | false | 5 | 20 | Error: Floor must be 1-5
            R16-BC-004 | number >= 1 false | ADMIN | 1 | 0 | false | 5 | 20 | Error: Spot number must be 1-99
            R16-BC-005 | number <= 99 false | ADMIN | 1 | 100 | false | 5 | 20 | Error: Spot number must be 1-99
            R16-BC-006 | !exists false | ADMIN | 1 | 7 | true | 5 | 20 | Error: Spot already exists
            R16-BC-007 | onFloor < capacity false | ADMIN | 1 | 7 | false | 20 | 20 | Error: Floor is full
            R16-BC-008 | All true | ADMIN | 1 | 7 | false | 5 | 20 | F1-07
            """)
    void addParkingSpotBranchCoverage(String id, String condition, Role role, int floor, int number, boolean exists, int onFloor, int capacity, String expected) {
        String input = "role=" + role + ", floor=" + floor + ", number=" + number + ", exists=" + exists + ", spotsOnFloor=" + onFloor + ", capacity=" + capacity;
        verify(id, condition, input, expected, () -> admin.addSpot(role, floor, number, exists, onFloor, capacity));
    }

    @DisplayName("R17 Update Parking Rate - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R17-SC-001 | All statements | ADMIN | 2.50 | Rate updated
            R17-SC-002 | Rule violation statement | CUSTOMER | 2.50 | Error: Administrator permission required
            """)
    void updateParkingRateStatementCoverage(String id, String condition, Role role, BigDecimal rate, String expected) {
        String input = "role=" + role + ", rate=" + rate;
        verify(id, condition, input, expected, () -> admin.updateRate(role, rate));
    }

    @DisplayName("R17 Update Parking Rate - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R17-BC-001 | actor is ADMIN false | CUSTOMER | 2.50 | Error: Administrator permission required
            R17-BC-002 | rate != null false | ADMIN |  | Error: Rate is required
            R17-BC-003 | decimals false | ADMIN | 1.255 | Error: Use at most two decimal places
            R17-BC-004 | rate >= 0.25 false | ADMIN | 0.10 | Error: Rate must be 0.25-10.00 JOD
            R17-BC-005 | rate <= 10 false | ADMIN | 11.00 | Error: Rate must be 0.25-10.00 JOD
            R17-BC-006 | All true | ADMIN | 2.50 | Rate updated
            """)
    void updateParkingRateBranchCoverage(String id, String condition, Role role, BigDecimal rate, String expected) {
        String input = "role=" + role + ", rate=" + rate;
        verify(id, condition, input, expected, () -> admin.updateRate(role, rate));
    }

    @DisplayName("R18 Floor Capacity - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R18-SC-001 | All statements | ADMIN | 20 | 10 | Capacity updated
            R18-SC-002 | Rule violation statement | CUSTOMER | 20 | 10 | Error: Administrator permission required
            """)
    void floorCapacityStatementCoverage(String id, String condition, Role role, int capacity, int existing, String expected) {
        String input = "role=" + role + ", capacity=" + capacity + ", existingSpots=" + existing;
        verify(id, condition, input, expected, () -> admin.setFloorCapacity(role, capacity, existing));
    }

    @DisplayName("R18 Floor Capacity - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R18-BC-001 | actor is ADMIN false | CUSTOMER | 20 | 10 | Error: Administrator permission required
            R18-BC-002 | capacity >= 1 false | ADMIN | 0 | 0 | Error: Capacity must be 1-50
            R18-BC-003 | capacity <= 50 false | ADMIN | 51 | 0 | Error: Capacity must be 1-50
            R18-BC-004 | capacity >= existing false | ADMIN | 5 | 10 | Error: Capacity is below the number of existing spots
            R18-BC-005 | All true | ADMIN | 20 | 10 | Capacity updated
            """)
    void floorCapacityBranchCoverage(String id, String condition, Role role, int capacity, int existing, String expected) {
        String input = "role=" + role + ", capacity=" + capacity + ", existingSpots=" + existing;
        verify(id, condition, input, expected, () -> admin.setFloorCapacity(role, capacity, existing));
    }

    @DisplayName("R19 Spot Maintenance - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R19-SC-001 | All statements | ADMIN | 8 | false | 2026-12-01T18:00
            R19-SC-002 | Rule violation statement | CUSTOMER | 8 | false | Error: Administrator permission required
            """)
    void spotMaintenanceStatementCoverage(String id, String condition, Role role, int hours, boolean booking, String expected) {
        String input = "role=" + role + ", hours=" + hours + ", hasReservation=" + booking + ", now=2026-12-01T10:00";
        verify(id, condition, input, expected, () -> admin.scheduleMaintenance(role, NOW, hours, booking));
    }

    @DisplayName("R19 Spot Maintenance - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R19-BC-001 | actor is ADMIN false | CUSTOMER | 8 | false | Error: Administrator permission required
            R19-BC-002 | hours >= 1 false | ADMIN | 0 | false | Error: Maintenance must be 1-72 hours
            R19-BC-003 | hours <= 72 false | ADMIN | 73 | false | Error: Maintenance must be 1-72 hours
            R19-BC-004 | !hasBooking false | ADMIN | 8 | true | Error: Spot has a reservation in this period
            R19-BC-005 | All true | ADMIN | 8 | false | 2026-12-01T18:00
            """)
    void spotMaintenanceBranchCoverage(String id, String condition, Role role, int hours, boolean booking, String expected) {
        String input = "role=" + role + ", hours=" + hours + ", hasReservation=" + booking + ", now=2026-12-01T10:00";
        verify(id, condition, input, expected, () -> admin.scheduleMaintenance(role, NOW, hours, booking));
    }

    @DisplayName("R20 Daily Reservation Limit - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R20-SC-001 | All statements | 1 | Remaining today = 1
            R20-SC-002 | Rule violation statement | 3 | Error: Daily reservation limit reached (3)
            """)
    void dailyReservationLimitStatementCoverage(String id, String condition, int today, String expected) {
        String input = "reservationsToday=" + today;
        verify(id, condition, input, expected, () -> "Remaining today = " + admin.checkDailyLimit(today));
    }

    @DisplayName("R20 Daily Reservation Limit - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R20-BC-001 | count >= 0 false | -1 | Error: Count cannot be negative
            R20-BC-002 | count < 3 false | 3 | Error: Daily reservation limit reached (3)
            R20-BC-003 | Both true | 0 | Remaining today = 2
            """)
    void dailyReservationLimitBranchCoverage(String id, String condition, int today, String expected) {
        String input = "reservationsToday=" + today;
        verify(id, condition, input, expected, () -> "Remaining today = " + admin.checkDailyLimit(today));
    }
}
