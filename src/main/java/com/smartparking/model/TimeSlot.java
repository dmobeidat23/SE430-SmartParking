package com.smartparking.model;

import java.time.LocalDateTime;

/** A booked period: the start is included, the end is not. */
public record TimeSlot(LocalDateTime start, LocalDateTime end) {
    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
