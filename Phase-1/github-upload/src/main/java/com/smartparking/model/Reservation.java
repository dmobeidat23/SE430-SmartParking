package com.smartparking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Reservation(int id, int userId, String spotCode, int spotId, LocalDateTime start,
                          int minutes, ReservationStatus status, BigDecimal paid) {
    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }
}
