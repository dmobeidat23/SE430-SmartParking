package com.smartparking.rules;

import static com.smartparking.rules.RuleException.require;

import com.smartparking.model.ReservationStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Requirements R11 to R15: pricing and payments. Money is in JOD with two decimals. */
public class PricingRules {
    private static final BigDecimal MAX_PAYMENT = new BigDecimal("500.00");

    /** R11. Every started hour is charged. */
    public BigDecimal calculateFee(int minutes, BigDecimal hourlyRate) {
        require(minutes >= 1 && minutes <= 1440, "Minutes must be 1-1440");
        require(hourlyRate != null && hourlyRate.signum() > 0, "Hourly rate must be positive");
        int hours = (minutes + 59) / 60;
        return money(hourlyRate.multiply(BigDecimal.valueOf(hours)));
    }

    /** R12 */
    public BigDecimal applyDiscount(BigDecimal fee, int hours) {
        require(fee != null && fee.signum() >= 0, "Fee cannot be negative");
        require(hours >= 1 && hours <= 24, "Hours must be 1-24");
        BigDecimal factor = BigDecimal.ONE;
        if (hours >= 10) {
            factor = new BigDecimal("0.80");
        } else if (hours >= 5) {
            factor = new BigDecimal("0.90");
        }
        return money(fee.multiply(factor));
    }

    /** R13 */
    public BigDecimal latePenalty(int minutesLate) {
        require(minutesLate >= 0, "Late minutes cannot be negative");
        if (minutesLate <= 15) {
            return money(BigDecimal.ZERO);
        }
        BigDecimal penalty = new BigDecimal("2.00");
        if (minutesLate > 60) {
            int extraHours = (minutesLate - 60 + 59) / 60;
            penalty = penalty.add(new BigDecimal("1.50").multiply(BigDecimal.valueOf(extraHours)));
        }
        return money(penalty);
    }

    /** R14. Returns the change. */
    public BigDecimal validatePayment(BigDecimal amountDue, BigDecimal amountPaid) {
        require(amountDue != null && amountDue.signum() > 0, "Amount due must be positive");
        require(amountPaid != null, "Payment amount is required");
        require(amountPaid.stripTrailingZeros().scale() <= 2, "Use at most two decimal places");
        require(amountPaid.compareTo(MAX_PAYMENT) <= 0, "Maximum payment is 500.00 JOD");
        require(amountPaid.compareTo(amountDue) >= 0, "Insufficient payment");
        return money(amountPaid.subtract(amountDue));
    }

    /** R15. Cancels a reservation and returns the refund. */
    public BigDecimal cancellationRefund(ReservationStatus status, BigDecimal paid, long minutesBeforeStart) {
        require(status == ReservationStatus.CONFIRMED, "Only a confirmed reservation can be cancelled");
        require(paid != null && paid.signum() >= 0, "Paid amount cannot be negative");
        require(minutesBeforeStart > 0, "Cannot cancel after the start time");
        if (minutesBeforeStart >= 1440) {
            return money(paid);
        }
        if (minutesBeforeStart >= 120) {
            return money(paid.multiply(new BigDecimal("0.50")));
        }
        return money(BigDecimal.ZERO);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
