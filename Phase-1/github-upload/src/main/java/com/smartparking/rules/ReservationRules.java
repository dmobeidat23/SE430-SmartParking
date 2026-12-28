package com.smartparking.rules;

import static com.smartparking.rules.RuleException.require;

import com.smartparking.model.ReservationStatus;
import com.smartparking.model.TimeSlot;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Requirements R06 to R10: reservations. */
public class ReservationRules {
    public static final int MIN_MINUTES = 30;
    public static final int MAX_MINUTES = 1440;

    /** R06 */
    public String checkAvailability(boolean underMaintenance, List<TimeSlot> booked, TimeSlot requested) {
        require(requested.end().isAfter(requested.start()), "End time must be after start time");
        require(!underMaintenance, "Spot is under maintenance");
        for (TimeSlot slot : booked) {
            if (slot.overlaps(requested)) {
                throw new RuleException("Spot is not available");
            }
        }
        return "Spot is available";
    }

    /** R07 */
    public String validateDuration(int minutes) {
        require(minutes >= MIN_MINUTES && minutes <= MAX_MINUTES,
                "Duration must be 30-1440 minutes");
        return "Duration accepted";
    }

    /** R08 */
    public String createReservation(LocalDateTime now, LocalDateTime start, int minutes,
                                    boolean spotAvailable) {
        long lead = Duration.between(now, start).toMinutes();
        require(lead >= 15 && lead <= 10_080, "Start must be 15 minutes to 7 days ahead");
        validateDuration(minutes);
        require(spotAvailable, "Spot is not available");
        return "Reservation created";
    }

    /** R09. Returns the new total duration in minutes. */
    public int extendReservation(ReservationStatus status, int currentMinutes, int extraMinutes,
                                 boolean slotFree) {
        require(status == ReservationStatus.CONFIRMED || status == ReservationStatus.CHECKED_IN,
                "Only an active reservation can be extended");
        require(extraMinutes >= 30 && extraMinutes <= 720, "Extension must be 30-720 minutes");
        int total = currentMinutes + extraMinutes;
        require(total <= MAX_MINUTES, "Total duration cannot exceed 1440 minutes");
        require(slotFree, "Spot is booked after your reservation");
        return total;
    }

    /** R10. minutesFromStart is negative before the start time. */
    public String checkIn(ReservationStatus status, long minutesFromStart) {
        require(status == ReservationStatus.CONFIRMED, "Only a confirmed reservation can check in");
        require(minutesFromStart >= -15, "Too early to check in");
        require(minutesFromStart <= 30, "Check-in window has closed");
        return "Checked in";
    }
}
