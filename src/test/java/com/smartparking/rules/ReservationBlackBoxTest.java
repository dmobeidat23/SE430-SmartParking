package com.smartparking.rules;

import com.smartparking.model.ReservationStatus;
import com.smartparking.support.TableTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Black-box tests: equivalence partitioning and 2-value boundary value analysis. */
@DisplayName("Reservation rules - black-box tests")
class ReservationBlackBoxTest extends TableTest {
    private final ReservationRules reservation = new ReservationRules();

    @DisplayName("R06 Spot Availability - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R06-EP-001 | No bookings | false | none | 10:00-11:00 | Spot is available
            R06-EP-002 | Booking at another time | false | 14:00-15:00 | 10:00-11:00 | Spot is available
            R06-EP-003 | Partial overlap | false | 10:30-11:30 | 10:00-11:00 | Error: Spot is not available
            R06-EP-004 | Request inside a booking | false | 09:00-12:00 | 10:00-11:00 | Error: Spot is not available
            R06-EP-005 | Spot under maintenance | true | none | 10:00-11:00 | Error: Spot is under maintenance
            R06-EP-006 | End before start | false | none | 11:00-10:00 | Error: End time must be after start time
            """)
    void spotAvailabilityEquivalencePartitioning(String id, String condition, boolean maintenance, String booked, String requested, String expected) {
        String input = "underMaintenance=" + maintenance + ", booked=" + booked + ", requested=" + requested;
        verify(id, condition, input, expected, () -> reservation.checkAvailability(maintenance, slots(booked), slot(requested)));
    }

    @DisplayName("R06 Spot Availability - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R06-BVA-001 | Starts 1 minute before a booking ends | false | 09:00-10:00 | 09:59-11:00 | Error: Spot is not available
            R06-BVA-002 | Starts when a booking ends | false | 09:00-10:00 | 10:00-11:00 | Spot is available
            R06-BVA-003 | Ends when a booking starts | false | 11:00-12:00 | 10:00-11:00 | Spot is available
            R06-BVA-004 | Ends 1 minute after a booking starts | false | 11:00-12:00 | 10:00-11:01 | Error: Spot is not available
            R06-BVA-005 | Length 0 minutes | false | none | 10:00-10:00 | Error: End time must be after start time
            R06-BVA-006 | Length 1 minute | false | none | 10:00-10:01 | Spot is available
            """)
    void spotAvailabilityBoundaryValues(String id, String condition, boolean maintenance, String booked, String requested, String expected) {
        String input = "underMaintenance=" + maintenance + ", booked=" + booked + ", requested=" + requested;
        verify(id, condition, input, expected, () -> reservation.checkAvailability(maintenance, slots(booked), slot(requested)));
    }

    @DisplayName("R07 Parking Duration Validation - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R07-EP-001 | Below range | 10 | Error: Duration must be 30-1440 minutes
            R07-EP-002 | Within range | 500 | Duration accepted
            R07-EP-003 | Above range | 3000 | Error: Duration must be 30-1440 minutes
            R07-EP-004 | Negative | -60 | Error: Duration must be 30-1440 minutes
            """)
    void parkingDurationValidationEquivalencePartitioning(String id, String condition, int minutes, String expected) {
        String input = "minutes=" + minutes;
        verify(id, condition, input, expected, () -> reservation.validateDuration(minutes));
    }

    @DisplayName("R07 Parking Duration Validation - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R07-BVA-001 | 29 minutes | 29 | Error: Duration must be 30-1440 minutes
            R07-BVA-002 | 30 minutes | 30 | Duration accepted
            R07-BVA-003 | 1440 minutes | 1440 | Duration accepted
            R07-BVA-004 | 1441 minutes | 1441 | Error: Duration must be 30-1440 minutes
            """)
    void parkingDurationValidationBoundaryValues(String id, String condition, int minutes, String expected) {
        String input = "minutes=" + minutes;
        verify(id, condition, input, expected, () -> reservation.validateDuration(minutes));
    }

    @DisplayName("R08 Create Reservation - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R08-EP-001 | All valid | 60 | 120 | true | Reservation created
            R08-EP-002 | Start in the past | -30 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            R08-EP-003 | Start too far ahead | 20000 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            R08-EP-004 | Duration too short | 60 | 10 | true | Error: Duration must be 30-1440 minutes
            R08-EP-005 | Duration too long | 60 | 2000 | true | Error: Duration must be 30-1440 minutes
            R08-EP-006 | Spot taken | 60 | 120 | false | Error: Spot is not available
            """)
    void createReservationEquivalencePartitioning(String id, String condition, long lead, int minutes, boolean free, String expected) {
        String input = "leadMinutes=" + lead + ", minutes=" + minutes + ", spotAvailable=" + free;
        verify(id, condition, input, expected, () -> reservation.createReservation(NOW, NOW.plusMinutes(lead), minutes, free));
    }

    @DisplayName("R08 Create Reservation - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R08-BVA-001 | Lead 14 | 14 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            R08-BVA-002 | Lead 15 | 15 | 120 | true | Reservation created
            R08-BVA-003 | Lead 10080 | 10080 | 120 | true | Reservation created
            R08-BVA-004 | Lead 10081 | 10081 | 120 | true | Error: Start must be 15 minutes to 7 days ahead
            R08-BVA-005 | Duration 29 | 60 | 29 | true | Error: Duration must be 30-1440 minutes
            R08-BVA-006 | Duration 30 | 60 | 30 | true | Reservation created
            R08-BVA-007 | Duration 1440 | 60 | 1440 | true | Reservation created
            R08-BVA-008 | Duration 1441 | 60 | 1441 | true | Error: Duration must be 30-1440 minutes
            """)
    void createReservationBoundaryValues(String id, String condition, long lead, int minutes, boolean free, String expected) {
        String input = "leadMinutes=" + lead + ", minutes=" + minutes + ", spotAvailable=" + free;
        verify(id, condition, input, expected, () -> reservation.createReservation(NOW, NOW.plusMinutes(lead), minutes, free));
    }

    @DisplayName("R09 Extend Reservation - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R09-EP-001 | Confirmed reservation | CONFIRMED | 120 | 60 | true | New duration = 180
            R09-EP-002 | Checked-in reservation | CHECKED_IN | 120 | 60 | true | New duration = 180
            R09-EP-003 | Cancelled reservation | CANCELLED | 120 | 60 | true | Error: Only an active reservation can be extended
            R09-EP-004 | Completed reservation | COMPLETED | 120 | 60 | true | Error: Only an active reservation can be extended
            R09-EP-005 | Extension too short | CONFIRMED | 120 | 10 | true | Error: Extension must be 30-720 minutes
            R09-EP-006 | Extension too long | CONFIRMED | 120 | 900 | true | Error: Extension must be 30-720 minutes
            R09-EP-007 | Total too long | CONFIRMED | 1200 | 480 | true | Error: Total duration cannot exceed 1440 minutes
            R09-EP-008 | Spot booked afterwards | CONFIRMED | 120 | 60 | false | Error: Spot is booked after your reservation
            """)
    void extendReservationEquivalencePartitioning(String id, String condition, ReservationStatus status, int current, int extra, boolean free, String expected) {
        String input = "status=" + status + ", currentMinutes=" + current + ", extraMinutes=" + extra + ", slotFree=" + free;
        verify(id, condition, input, expected, () -> "New duration = " + reservation.extendReservation(status, current, extra, free));
    }

    @DisplayName("R09 Extend Reservation - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R09-BVA-001 | Extension 29 | CONFIRMED | 120 | 29 | true | Error: Extension must be 30-720 minutes
            R09-BVA-002 | Extension 30 | CONFIRMED | 120 | 30 | true | New duration = 150
            R09-BVA-003 | Extension 720 | CONFIRMED | 120 | 720 | true | New duration = 840
            R09-BVA-004 | Extension 721 | CONFIRMED | 120 | 721 | true | Error: Extension must be 30-720 minutes
            R09-BVA-005 | Total 1440 | CONFIRMED | 1410 | 30 | true | New duration = 1440
            R09-BVA-006 | Total 1441 | CONFIRMED | 1411 | 30 | true | Error: Total duration cannot exceed 1440 minutes
            """)
    void extendReservationBoundaryValues(String id, String condition, ReservationStatus status, int current, int extra, boolean free, String expected) {
        String input = "status=" + status + ", currentMinutes=" + current + ", extraMinutes=" + extra + ", slotFree=" + free;
        verify(id, condition, input, expected, () -> "New duration = " + reservation.extendReservation(status, current, extra, free));
    }

    @DisplayName("R10 Check In - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R10-EP-001 | Too early | CONFIRMED | -120 | Error: Too early to check in
            R10-EP-002 | Inside the window | CONFIRMED | 0 | Checked in
            R10-EP-003 | Too late | CONFIRMED | 120 | Error: Check-in window has closed
            R10-EP-004 | Cancelled | CANCELLED | 0 | Error: Only a confirmed reservation can check in
            R10-EP-005 | Already checked in | CHECKED_IN | 0 | Error: Only a confirmed reservation can check in
            """)
    void checkInEquivalencePartitioning(String id, String condition, ReservationStatus status, long fromStart, String expected) {
        String input = "status=" + status + ", minutesFromStart=" + fromStart;
        verify(id, condition, input, expected, () -> reservation.checkIn(status, fromStart));
    }

    @DisplayName("R10 Check In - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R10-BVA-001 | -16 minutes | CONFIRMED | -16 | Error: Too early to check in
            R10-BVA-002 | -15 minutes | CONFIRMED | -15 | Checked in
            R10-BVA-003 | 30 minutes | CONFIRMED | 30 | Checked in
            R10-BVA-004 | 31 minutes | CONFIRMED | 31 | Error: Check-in window has closed
            """)
    void checkInBoundaryValues(String id, String condition, ReservationStatus status, long fromStart, String expected) {
        String input = "status=" + status + ", minutesFromStart=" + fromStart;
        verify(id, condition, input, expected, () -> reservation.checkIn(status, fromStart));
    }
}
