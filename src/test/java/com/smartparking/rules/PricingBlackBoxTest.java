package com.smartparking.rules;

import com.smartparking.model.ReservationStatus;
import com.smartparking.support.TableTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Black-box tests: equivalence partitioning and 2-value boundary value analysis. */
@DisplayName("Pricing rules - black-box tests")
class PricingBlackBoxTest extends TableTest {
    private final PricingRules pricing = new PricingRules();

    @DisplayName("R11 Parking Fee Calculation - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R11-EP-001 | Valid stay | 90 | 1.50 | 3.00
            R11-EP-002 | No minutes | -20 | 1.50 | Error: Minutes must be 1-1440
            R11-EP-003 | More than a day | 3000 | 1.50 | Error: Minutes must be 1-1440
            R11-EP-004 | Zero rate | 60 | 0 | Error: Hourly rate must be positive
            R11-EP-005 | Negative rate | 60 | -1.00 | Error: Hourly rate must be positive
            R11-EP-006 | Rate missing | 60 |  | Error: Hourly rate must be positive
            """)
    void parkingFeeCalculationEquivalencePartitioning(String id, String condition, int minutes, BigDecimal rate, String expected) {
        String input = "minutes=" + minutes + ", hourlyRate=" + rate;
        verify(id, condition, input, expected, () -> pricing.calculateFee(minutes, rate));
    }

    @DisplayName("R11 Parking Fee Calculation - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R11-BVA-001 | 0 minutes | 0 | 1.00 | Error: Minutes must be 1-1440
            R11-BVA-002 | 1 minute | 1 | 1.00 | 1.00
            R11-BVA-003 | 60 minutes | 60 | 1.00 | 1.00
            R11-BVA-004 | 61 minutes | 61 | 1.00 | 2.00
            R11-BVA-005 | 1440 minutes | 1440 | 1.00 | 24.00
            R11-BVA-006 | 1441 minutes | 1441 | 1.00 | Error: Minutes must be 1-1440
            R11-BVA-007 | Rate 0.00 | 60 | 0.00 | Error: Hourly rate must be positive
            R11-BVA-008 | Rate 0.01 | 60 | 0.01 | 0.01
            """)
    void parkingFeeCalculationBoundaryValues(String id, String condition, int minutes, BigDecimal rate, String expected) {
        String input = "minutes=" + minutes + ", hourlyRate=" + rate;
        verify(id, condition, input, expected, () -> pricing.calculateFee(minutes, rate));
    }

    @DisplayName("R12 Duration Discount - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R12-EP-001 | No discount | 10.00 | 2 | 10.00
            R12-EP-002 | 10% discount | 10.00 | 7 | 9.00
            R12-EP-003 | 20% discount | 10.00 | 15 | 8.00
            R12-EP-004 | Hours below range | 10.00 | -3 | Error: Hours must be 1-24
            R12-EP-005 | Hours above range | 10.00 | 40 | Error: Hours must be 1-24
            R12-EP-006 | Negative fee | -5.00 | 2 | Error: Fee cannot be negative
            """)
    void durationDiscountEquivalencePartitioning(String id, String condition, BigDecimal fee, int hours, String expected) {
        String input = "fee=" + fee + ", hours=" + hours;
        verify(id, condition, input, expected, () -> pricing.applyDiscount(fee, hours));
    }

    @DisplayName("R12 Duration Discount - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R12-BVA-001 | 0 hours | 10.00 | 0 | Error: Hours must be 1-24
            R12-BVA-002 | 1 hour | 10.00 | 1 | 10.00
            R12-BVA-003 | 4 hours | 10.00 | 4 | 10.00
            R12-BVA-004 | 5 hours | 10.00 | 5 | 9.00
            R12-BVA-005 | 9 hours | 10.00 | 9 | 9.00
            R12-BVA-006 | 10 hours | 10.00 | 10 | 8.00
            R12-BVA-007 | 24 hours | 10.00 | 24 | 8.00
            R12-BVA-008 | 25 hours | 10.00 | 25 | Error: Hours must be 1-24
            R12-BVA-009 | Fee -0.01 | -0.01 | 2 | Error: Fee cannot be negative
            R12-BVA-010 | Fee 0.00 | 0.00 | 2 | 0.00
            """)
    void durationDiscountBoundaryValues(String id, String condition, BigDecimal fee, int hours, String expected) {
        String input = "fee=" + fee + ", hours=" + hours;
        verify(id, condition, input, expected, () -> pricing.applyDiscount(fee, hours));
    }

    @DisplayName("R13 Late Penalty - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R13-EP-001 | Negative | -10 | Error: Late minutes cannot be negative
            R13-EP-002 | Within grace time | 5 | 0.00
            R13-EP-003 | Short delay | 30 | 2.00
            R13-EP-004 | Long delay | 150 | 5.00
            """)
    void latePenaltyEquivalencePartitioning(String id, String condition, int late, String expected) {
        String input = "minutesLate=" + late;
        verify(id, condition, input, expected, () -> pricing.latePenalty(late));
    }

    @DisplayName("R13 Late Penalty - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R13-BVA-001 | -1 minute | -1 | Error: Late minutes cannot be negative
            R13-BVA-002 | 0 minutes | 0 | 0.00
            R13-BVA-003 | 15 minutes | 15 | 0.00
            R13-BVA-004 | 16 minutes | 16 | 2.00
            R13-BVA-005 | 60 minutes | 60 | 2.00
            R13-BVA-006 | 61 minutes | 61 | 3.50
            R13-BVA-007 | 120 minutes | 120 | 3.50
            R13-BVA-008 | 121 minutes | 121 | 5.00
            """)
    void latePenaltyBoundaryValues(String id, String condition, int late, String expected) {
        String input = "minutesLate=" + late;
        verify(id, condition, input, expected, () -> pricing.latePenalty(late));
    }

    @DisplayName("R14 Payment Amount Validation - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R14-EP-001 | Exact amount | 10.00 | 10.00 | 0.00
            R14-EP-002 | More than due | 10.00 | 20.00 | 10.00
            R14-EP-003 | Less than due | 10.00 | 4.00 | Error: Insufficient payment
            R14-EP-004 | Above the maximum | 10.00 | 900.00 | Error: Maximum payment is 500.00 JOD
            R14-EP-005 | Three decimals | 10.00 | 10.005 | Error: Use at most two decimal places
            R14-EP-006 | Payment missing | 10.00 |  | Error: Payment amount is required
            R14-EP-007 | Nothing due | 0 | 10.00 | Error: Amount due must be positive
            """)
    void paymentAmountValidationEquivalencePartitioning(String id, String condition, BigDecimal due, BigDecimal paid, String expected) {
        String input = "amountDue=" + due + ", amountPaid=" + paid;
        verify(id, condition, input, expected, () -> pricing.validatePayment(due, paid));
    }

    @DisplayName("R14 Payment Amount Validation - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R14-BVA-001 | Paid = due - 0.01 | 10.00 | 9.99 | Error: Insufficient payment
            R14-BVA-002 | Paid = due | 10.00 | 10.00 | 0.00
            R14-BVA-003 | Paid 500.00 | 10.00 | 500.00 | 490.00
            R14-BVA-004 | Paid 500.01 | 10.00 | 500.01 | Error: Maximum payment is 500.00 JOD
            R14-BVA-005 | Due 0.00 | 0.00 | 1.00 | Error: Amount due must be positive
            R14-BVA-006 | Due 0.01 | 0.01 | 1.00 | 0.99
            """)
    void paymentAmountValidationBoundaryValues(String id, String condition, BigDecimal due, BigDecimal paid, String expected) {
        String input = "amountDue=" + due + ", amountPaid=" + paid;
        verify(id, condition, input, expected, () -> pricing.validatePayment(due, paid));
    }

    @DisplayName("R15 Cancellation and Refund - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R15-EP-001 | Early cancellation | CONFIRMED | 20.00 | 3000 | 20.00
            R15-EP-002 | Same-day cancellation | CONFIRMED | 20.00 | 600 | 10.00
            R15-EP-003 | Last-minute cancellation | CONFIRMED | 20.00 | 60 | 0.00
            R15-EP-004 | After the start | CONFIRMED | 20.00 | -30 | Error: Cannot cancel after the start time
            R15-EP-005 | Not confirmed | COMPLETED | 20.00 | 600 | Error: Only a confirmed reservation can be cancelled
            R15-EP-006 | Negative paid amount | CONFIRMED | -5.00 | 600 | Error: Paid amount cannot be negative
            """)
    void cancellationAndRefundEquivalencePartitioning(String id, String condition, ReservationStatus status, BigDecimal paid, long before, String expected) {
        String input = "status=" + status + ", paid=" + paid + ", minutesBeforeStart=" + before;
        verify(id, condition, input, expected, () -> pricing.cancellationRefund(status, paid, before));
    }

    @DisplayName("R15 Cancellation and Refund - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R15-BVA-001 | 0 minutes before | CONFIRMED | 20.00 | 0 | Error: Cannot cancel after the start time
            R15-BVA-002 | 1 minute before | CONFIRMED | 20.00 | 1 | 0.00
            R15-BVA-003 | 119 minutes | CONFIRMED | 20.00 | 119 | 0.00
            R15-BVA-004 | 120 minutes | CONFIRMED | 20.00 | 120 | 10.00
            R15-BVA-005 | 1439 minutes | CONFIRMED | 20.00 | 1439 | 10.00
            R15-BVA-006 | 1440 minutes | CONFIRMED | 20.00 | 1440 | 20.00
            """)
    void cancellationAndRefundBoundaryValues(String id, String condition, ReservationStatus status, BigDecimal paid, long before, String expected) {
        String input = "status=" + status + ", paid=" + paid + ", minutesBeforeStart=" + before;
        verify(id, condition, input, expected, () -> pricing.cancellationRefund(status, paid, before));
    }
}
