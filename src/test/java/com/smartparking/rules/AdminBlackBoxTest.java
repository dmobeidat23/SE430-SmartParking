package com.smartparking.rules;

import com.smartparking.model.Role;
import com.smartparking.support.TableTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Black-box tests: equivalence partitioning and 2-value boundary value analysis. */
@DisplayName("Administration rules - black-box tests")
class AdminBlackBoxTest extends TableTest {
    private final AdminRules admin = new AdminRules();

    @DisplayName("R16 Add Parking Spot - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R16-EP-001 | Valid spot | ADMIN | 2 | 7 | false | 5 | 20 | F2-07
            R16-EP-002 | Not an administrator | CUSTOMER | 2 | 7 | false | 5 | 20 | Error: Administrator permission required
            R16-EP-003 | Floor below range | ADMIN | -2 | 7 | false | 5 | 20 | Error: Floor must be 1-5
            R16-EP-004 | Floor above range | ADMIN | 9 | 7 | false | 5 | 20 | Error: Floor must be 1-5
            R16-EP-005 | Number below range | ADMIN | 2 | -4 | false | 5 | 20 | Error: Spot number must be 1-99
            R16-EP-006 | Number above range | ADMIN | 2 | 500 | false | 5 | 20 | Error: Spot number must be 1-99
            R16-EP-007 | Duplicate spot | ADMIN | 2 | 7 | true | 5 | 20 | Error: Spot already exists
            R16-EP-008 | Floor full | ADMIN | 2 | 7 | false | 30 | 20 | Error: Floor is full
            """)
    void addParkingSpotEquivalencePartitioning(String id, String condition, Role role, int floor, int number, boolean exists, int onFloor, int capacity, String expected) {
        String input = "role=" + role + ", floor=" + floor + ", number=" + number + ", exists=" + exists + ", spotsOnFloor=" + onFloor + ", capacity=" + capacity;
        verify(id, condition, input, expected, () -> admin.addSpot(role, floor, number, exists, onFloor, capacity));
    }

    @DisplayName("R16 Add Parking Spot - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R16-BVA-001 | Floor 0 | ADMIN | 0 | 7 | false | 5 | 20 | Error: Floor must be 1-5
            R16-BVA-002 | Floor 1 | ADMIN | 1 | 7 | false | 5 | 20 | F1-07
            R16-BVA-003 | Floor 5 | ADMIN | 5 | 7 | false | 5 | 20 | F5-07
            R16-BVA-004 | Floor 6 | ADMIN | 6 | 7 | false | 5 | 20 | Error: Floor must be 1-5
            R16-BVA-005 | Number 0 | ADMIN | 1 | 0 | false | 5 | 20 | Error: Spot number must be 1-99
            R16-BVA-006 | Number 1 | ADMIN | 1 | 1 | false | 5 | 20 | F1-01
            R16-BVA-007 | Number 99 | ADMIN | 1 | 99 | false | 5 | 20 | F1-99
            R16-BVA-008 | Number 100 | ADMIN | 1 | 100 | false | 5 | 20 | Error: Spot number must be 1-99
            R16-BVA-009 | 19 of 20 spots used | ADMIN | 1 | 30 | false | 19 | 20 | F1-30
            R16-BVA-010 | 20 of 20 spots used | ADMIN | 1 | 30 | false | 20 | 20 | Error: Floor is full
            """)
    void addParkingSpotBoundaryValues(String id, String condition, Role role, int floor, int number, boolean exists, int onFloor, int capacity, String expected) {
        String input = "role=" + role + ", floor=" + floor + ", number=" + number + ", exists=" + exists + ", spotsOnFloor=" + onFloor + ", capacity=" + capacity;
        verify(id, condition, input, expected, () -> admin.addSpot(role, floor, number, exists, onFloor, capacity));
    }

    @DisplayName("R17 Update Parking Rate - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R17-EP-001 | Valid rate | ADMIN | 2.50 | Rate updated
            R17-EP-002 | Below range | ADMIN | 0.10 | Error: Rate must be 0.25-10.00 JOD
            R17-EP-003 | Above range | ADMIN | 50.00 | Error: Rate must be 0.25-10.00 JOD
            R17-EP-004 | Three decimals | ADMIN | 1.255 | Error: Use at most two decimal places
            R17-EP-005 | Rate missing | ADMIN |  | Error: Rate is required
            R17-EP-006 | Not an administrator | CUSTOMER | 2.50 | Error: Administrator permission required
            """)
    void updateParkingRateEquivalencePartitioning(String id, String condition, Role role, BigDecimal rate, String expected) {
        String input = "role=" + role + ", rate=" + rate;
        verify(id, condition, input, expected, () -> admin.updateRate(role, rate));
    }

    @DisplayName("R17 Update Parking Rate - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R17-BVA-001 | 0.24 | ADMIN | 0.24 | Error: Rate must be 0.25-10.00 JOD
            R17-BVA-002 | 0.25 | ADMIN | 0.25 | Rate updated
            R17-BVA-003 | 10.00 | ADMIN | 10.00 | Rate updated
            R17-BVA-004 | 10.01 | ADMIN | 10.01 | Error: Rate must be 0.25-10.00 JOD
            """)
    void updateParkingRateBoundaryValues(String id, String condition, Role role, BigDecimal rate, String expected) {
        String input = "role=" + role + ", rate=" + rate;
        verify(id, condition, input, expected, () -> admin.updateRate(role, rate));
    }

    @DisplayName("R18 Floor Capacity - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R18-EP-001 | Valid capacity | ADMIN | 20 | 10 | Capacity updated
            R18-EP-002 | Below range | ADMIN | -5 | 0 | Error: Capacity must be 1-50
            R18-EP-003 | Above range | ADMIN | 90 | 10 | Error: Capacity must be 1-50
            R18-EP-004 | Below existing spots | ADMIN | 5 | 10 | Error: Capacity is below the number of existing spots
            R18-EP-005 | Not an administrator | CUSTOMER | 20 | 10 | Error: Administrator permission required
            """)
    void floorCapacityEquivalencePartitioning(String id, String condition, Role role, int capacity, int existing, String expected) {
        String input = "role=" + role + ", capacity=" + capacity + ", existingSpots=" + existing;
        verify(id, condition, input, expected, () -> admin.setFloorCapacity(role, capacity, existing));
    }

    @DisplayName("R18 Floor Capacity - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R18-BVA-001 | Capacity 0 | ADMIN | 0 | 0 | Error: Capacity must be 1-50
            R18-BVA-002 | Capacity 1 | ADMIN | 1 | 0 | Capacity updated
            R18-BVA-003 | Capacity 50 | ADMIN | 50 | 10 | Capacity updated
            R18-BVA-004 | Capacity 51 | ADMIN | 51 | 10 | Error: Capacity must be 1-50
            R18-BVA-005 | One below existing | ADMIN | 9 | 10 | Error: Capacity is below the number of existing spots
            R18-BVA-006 | Equal to existing | ADMIN | 10 | 10 | Capacity updated
            """)
    void floorCapacityBoundaryValues(String id, String condition, Role role, int capacity, int existing, String expected) {
        String input = "role=" + role + ", capacity=" + capacity + ", existingSpots=" + existing;
        verify(id, condition, input, expected, () -> admin.setFloorCapacity(role, capacity, existing));
    }

    @DisplayName("R19 Spot Maintenance - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R19-EP-001 | Valid period | ADMIN | 8 | false | 2026-12-01T18:00
            R19-EP-002 | Below range | ADMIN | -2 | false | Error: Maintenance must be 1-72 hours
            R19-EP-003 | Above range | ADMIN | 200 | false | Error: Maintenance must be 1-72 hours
            R19-EP-004 | Spot reserved | ADMIN | 8 | true | Error: Spot has a reservation in this period
            R19-EP-005 | Not an administrator | CUSTOMER | 8 | false | Error: Administrator permission required
            """)
    void spotMaintenanceEquivalencePartitioning(String id, String condition, Role role, int hours, boolean booking, String expected) {
        String input = "role=" + role + ", hours=" + hours + ", hasReservation=" + booking + ", now=2026-12-01T10:00";
        verify(id, condition, input, expected, () -> admin.scheduleMaintenance(role, NOW, hours, booking));
    }

    @DisplayName("R19 Spot Maintenance - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R19-BVA-001 | 0 hours | ADMIN | 0 | false | Error: Maintenance must be 1-72 hours
            R19-BVA-002 | 1 hour | ADMIN | 1 | false | 2026-12-01T11:00
            R19-BVA-003 | 72 hours | ADMIN | 72 | false | 2026-12-04T10:00
            R19-BVA-004 | 73 hours | ADMIN | 73 | false | Error: Maintenance must be 1-72 hours
            """)
    void spotMaintenanceBoundaryValues(String id, String condition, Role role, int hours, boolean booking, String expected) {
        String input = "role=" + role + ", hours=" + hours + ", hasReservation=" + booking + ", now=2026-12-01T10:00";
        verify(id, condition, input, expected, () -> admin.scheduleMaintenance(role, NOW, hours, booking));
    }

    @DisplayName("R20 Daily Reservation Limit - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R20-EP-001 | Under the limit | 1 | Remaining today = 1
            R20-EP-002 | Over the limit | 7 | Error: Daily reservation limit reached (3)
            R20-EP-003 | Negative count | -5 | Error: Count cannot be negative
            """)
    void dailyReservationLimitEquivalencePartitioning(String id, String condition, int today, String expected) {
        String input = "reservationsToday=" + today;
        verify(id, condition, input, expected, () -> "Remaining today = " + admin.checkDailyLimit(today));
    }

    @DisplayName("R20 Daily Reservation Limit - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R20-BVA-001 | -1 | -1 | Error: Count cannot be negative
            R20-BVA-002 | 0 | 0 | Remaining today = 2
            R20-BVA-003 | 2 | 2 | Remaining today = 0
            R20-BVA-004 | 3 | 3 | Error: Daily reservation limit reached (3)
            """)
    void dailyReservationLimitBoundaryValues(String id, String condition, int today, String expected) {
        String input = "reservationsToday=" + today;
        verify(id, condition, input, expected, () -> "Remaining today = " + admin.checkDailyLimit(today));
    }
}
