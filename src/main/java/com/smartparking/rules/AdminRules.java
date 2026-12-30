package com.smartparking.rules;

import static com.smartparking.rules.RuleException.require;

import com.smartparking.model.Role;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Requirements R16 to R20: parking administration and limits. */
public class AdminRules {
    public static final int DAILY_LIMIT = 3;

    /** R16. Returns the spot code. */
    public String addSpot(Role actor, int floor, int number, boolean exists,
                          int spotsOnFloor, int floorCapacity) {
        requireAdmin(actor);
        require(floor >= 1 && floor <= 5, "Floor must be 1-5");
        require(number >= 1 && number <= 99, "Spot number must be 1-99");
        require(!exists, "Spot already exists");
        require(spotsOnFloor < floorCapacity, "Floor is full");
        return String.format("F%d-%02d", floor, number);
    }

    /** R17 */
    public String updateRate(Role actor, BigDecimal rate) {
        requireAdmin(actor);
        require(rate != null, "Rate is required");
        require(rate.stripTrailingZeros().scale() <= 2, "Use at most two decimal places");
        require(rate.compareTo(new BigDecimal("0.25")) >= 0 && rate.compareTo(new BigDecimal("10.00")) <= 0,
                "Rate must be 0.25-10.00 JOD");
        return "Rate updated";
    }

    /** R18 */
    public String setFloorCapacity(Role actor, int capacity, int existingSpots) {
        requireAdmin(actor);
        require(capacity >= 1 && capacity <= 50, "Capacity must be 1-50");
        require(capacity >= existingSpots, "Capacity is below the number of existing spots");
        return "Capacity updated";
    }

    /** R19. Returns the time the maintenance ends. */
    public LocalDateTime scheduleMaintenance(Role actor, LocalDateTime now, int hours, boolean hasBooking) {
        requireAdmin(actor);
        require(hours >= 1 && hours <= 72, "Maintenance must be 1-72 hours");
        require(!hasBooking, "Spot has a reservation in this period");
        return now.plusHours(hours);
    }

    /** R20. Returns how many reservations remain today after this one. */
    public int checkDailyLimit(int reservationsToday) {
        require(reservationsToday >= 0, "Count cannot be negative");
        require(reservationsToday < DAILY_LIMIT, "Daily reservation limit reached (3)");
        return DAILY_LIMIT - reservationsToday - 1;
    }

    private void requireAdmin(Role actor) {
        require(actor == Role.ADMIN, "Administrator permission required");
    }
}
