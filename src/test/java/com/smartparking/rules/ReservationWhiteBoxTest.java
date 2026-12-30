package com.smartparking.rules;

import com.smartparking.model.ReservationStatus;
import com.smartparking.support.TableTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** White-box tests: statement and branch coverage. */
@DisplayName("Reservation rules - white-box tests")
class ReservationWhiteBoxTest extends TableTest {
    private final ReservationRules reservation = new ReservationRules();

    @DisplayName("R06 Spot Availability - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R06-SC-001 | Loop body and success return | false | 14:00-15:00 | 10:00-11:00 | Spot is available
            R06-SC-002 | Overlap throw statement | false | 10:30-11:30 | 10:00-11:00 | Error: Spot is not available
            """)
    void spotAvailabilityStatementCoverage(String id, String condition, boolean maintenance, String booked, String requested, String expected) {
        String input = "underMaintenance=" + maintenance + ", booked=" + booked + ", requested=" + requested;
        verify(id, condition, input, expected, () -> reservation.checkAvailability(maintenance, slots(booked), slot(requested)));
    }

    @DisplayName("R06 Spot Availability - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R06-BC-001 | End after start false | false | none | 10:00-10:00 | Error: End time must be after start time
            R06-BC-002 | !underMaintenance false | true | none | 10:00-11:00 | Error: Spot is under maintenance
            R06-BC-003 | Loop runs zero times | false | none | 10:00-11:00 | Spot is available
            R06-BC-004 | Booking after request (first overlap test false) | false | 14:00-15:00 | 10:00-11:00 | Spot is available
            R06-BC-005 | Booking before request (second overlap test false) | false | 08:00-09:00 | 10:00-11:00 | Spot is available
            R06-BC-006 | Overlap true | false | 10:30-11:30 | 10:00-11:00 | Error: Spot is not available
            """)
    void spotAvailabilityBranchCoverage(String id, String condition, boolean maintenance, String booked, String requested, String expected) {
        String input = "underMaintenance=" + maintenance + ", booked=" + booked + ", requested=" + requested;
        verify(id, condition, input, expected, () -> reservation.checkAvailability(maintenance, slots(booked), slot(requested)));
    }

    @DisplayName("R07 Parking Duration Validation - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R07-SC-001 | Success return | 60 | Duration accepted
            R07-SC-002 | Rule violation statement | 10 | Error: Duration must be 30-1440 minutes
            """)
    void parkingDurationValidationStatementCoverage(String id, String condition, int minutes, String expected) {
        String input = "minutes=" + minutes;
        verify(id, condition, input, expected, () -> reservation.validateDuration(minutes));
    }

    @DisplayName("R07 Parking Duration Validation - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R07-BC-001 | minutes >= 30 false | 29 | Error: Duration must be 30-1440 minutes
            R07-BC-002 | minutes <= 1440 false | 1441 | Error: Duration must be 30-1440 minutes
            R07-BC-003 | Both true | 60 | Duration accepted
            """)
    void parkingDurationValidationBranchCoverage(String id, String condition, int minutes, String expected) {
        String input = "minutes=" + minutes;
        verify(id, condition, input, expected, () -> reservation.validateDuration(minutes));
    }

    @DisplayName("R08 Create Reservation - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R08-SC-001 | All statements | 60 | 120 | true | Reservation created
            R08-SC-002 | Rule violation statement | 0 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            """)
    void createReservationStatementCoverage(String id, String condition, long lead, int minutes, boolean free, String expected) {
        String input = "leadMinutes=" + lead + ", minutes=" + minutes + ", spotAvailable=" + free;
        verify(id, condition, input, expected, () -> reservation.createReservation(NOW, NOW.plusMinutes(lead), minutes, free));
    }

    @DisplayName("R08 Create Reservation - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R08-BC-001 | lead >= 15 false | 14 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            R08-BC-002 | lead <= 10080 false | 10081 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            R08-BC-003 | spotAvailable false | 60 | 120 | false | Error: Spot is not available
            R08-BC-004 | All true | 60 | 120 | true | Reservation created
            """)
    void createReservationBranchCoverage(String id, String condition, long lead, int minutes, boolean free, String expected) {
        String input = "leadMinutes=" + lead + ", minutes=" + minutes + ", spotAvailable=" + free;
        verify(id, condition, input, expected, () -> reservation.createReservation(NOW, NOW.plusMinutes(lead), minutes, free));
    }

    @DisplayName("R09 Extend Reservation - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R09-SC-001 | All statements | CONFIRMED | 120 | 60 | true | New duration = 180
            R09-SC-002 | Rule violation statement | CANCELLED | 120 | 60 | true | Error: Only an active reservation can be extended
            """)
    void extendReservationStatementCoverage(String id, String condition, ReservationStatus status, int current, int extra, boolean free, String expected) {
        String input = "status=" + status + ", currentMinutes=" + current + ", extraMinutes=" + extra + ", slotFree=" + free;
        verify(id, condition, input, expected, () -> "New duration = " + reservation.extendReservation(status, current, extra, free));
    }

    @DisplayName("R09 Extend Reservation - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R09-BC-001 | CONFIRMED true | CONFIRMED | 120 | 60 | true | New duration = 180
            R09-BC-002 | CHECKED_IN true | CHECKED_IN | 120 | 60 | true | New duration = 180
            R09-BC-003 | Both statuses false | CANCELLED | 120 | 60 | true | Error: Only an active reservation can be extended
            R09-BC-004 | extra >= 30 false | CONFIRMED | 120 | 29 | true | Error: Extension must be 30-720 minutes
            R09-BC-005 | extra <= 720 false | CONFIRMED | 120 | 721 | true | Error: Extension must be 30-720 minutes
            R09-BC-006 | total <= 1440 false | CONFIRMED | 1440 | 30 | true | Error: Total duration cannot exceed 1440 minutes
            R09-BC-007 | slotFree false | CONFIRMED | 120 | 60 | false | Error: Spot is booked after your reservation
            """)
    void extendReservationBranchCoverage(String id, String condition, ReservationStatus status, int current, int extra, boolean free, String expected) {
        String input = "status=" + status + ", currentMinutes=" + current + ", extraMinutes=" + extra + ", slotFree=" + free;
        verify(id, condition, input, expected, () -> "New duration = " + reservation.extendReservation(status, current, extra, free));
    }

    @DisplayName("R10 Check In - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R10-SC-001 | Success return | CONFIRMED | 0 | Checked in
            R10-SC-002 | Rule violation statement | CANCELLED | 0 | Error: Only a confirmed reservation can check in
            """)
    void checkInStatementCoverage(String id, String condition, ReservationStatus status, long fromStart, String expected) {
        String input = "status=" + status + ", minutesFromStart=" + fromStart;
        verify(id, condition, input, expected, () -> reservation.checkIn(status, fromStart));
    }

    @DisplayName("R10 Check In - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R10-BC-001 | status is CONFIRMED false | CANCELLED | 0 | Error: Only a confirmed reservation can check in
            R10-BC-002 | from >= -15 false | CONFIRMED | -16 | Error: Too early to check in
            R10-BC-003 | from <= 30 false | CONFIRMED | 31 | Error: Check-in window has closed
            R10-BC-004 | All true | CONFIRMED | 0 | Checked in
            """)
    void checkInBranchCoverage(String id, String condition, ReservationStatus status, long fromStart, String expected) {
        String input = "status=" + status + ", minutesFromStart=" + fromStart;
        verify(id, condition, input, expected, () -> reservation.checkIn(status, fromStart));
    }
}
