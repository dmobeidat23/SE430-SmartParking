package com.smartparking.rules;

import com.smartparking.model.ReservationStatus;
import com.smartparking.support.TableTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** White-box tests: statement and branch coverage. */
@DisplayName("Pricing rules - white-box tests")
class PricingWhiteBoxTest extends TableTest {
    private final PricingRules pricing = new PricingRules();

    @DisplayName("R11 Parking Fee Calculation - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R11-SC-001 | All statements | 90 | 1.50 | 3.00
            R11-SC-002 | Rule violation statement | 0 | 1.50 | Error: Minutes must be 1-1440
            """)
    void parkingFeeCalculationStatementCoverage(String id, String condition, int minutes, BigDecimal rate, String expected) {
        String input = "minutes=" + minutes + ", hourlyRate=" + rate;
        verify(id, condition, input, expected, () -> pricing.calculateFee(minutes, rate));
    }

    @DisplayName("R11 Parking Fee Calculation - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R11-BC-001 | minutes >= 1 false | 0 | 1.00 | Error: Minutes must be 1-1440
            R11-BC-002 | minutes <= 1440 false | 1441 | 1.00 | Error: Minutes must be 1-1440
            R11-BC-003 | rate != null false | 60 |  | Error: Hourly rate must be positive
            R11-BC-004 | rate > 0 false | 60 | 0 | Error: Hourly rate must be positive
            R11-BC-005 | All true | 60 | 1.00 | 1.00
            """)
    void parkingFeeCalculationBranchCoverage(String id, String condition, int minutes, BigDecimal rate, String expected) {
        String input = "minutes=" + minutes + ", hourlyRate=" + rate;
        verify(id, condition, input, expected, () -> pricing.calculateFee(minutes, rate));
    }

    @DisplayName("R12 Duration Discount - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R12-SC-001 | 20% branch | 10.00 | 12 | 8.00
            R12-SC-002 | 10% branch | 10.00 | 7 | 9.00
            R12-SC-003 | Rule violation statement | 10.00 | 0 | Error: Hours must be 1-24
            """)
    void durationDiscountStatementCoverage(String id, String condition, BigDecimal fee, int hours, String expected) {
        String input = "fee=" + fee + ", hours=" + hours;
        verify(id, condition, input, expected, () -> pricing.applyDiscount(fee, hours));
    }

    @DisplayName("R12 Duration Discount - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R12-BC-001 | fee != null false |  | 2 | Error: Fee cannot be negative
            R12-BC-002 | fee >= 0 false | -1.00 | 2 | Error: Fee cannot be negative
            R12-BC-003 | hours >= 1 false | 10.00 | 0 | Error: Hours must be 1-24
            R12-BC-004 | hours <= 24 false | 10.00 | 25 | Error: Hours must be 1-24
            R12-BC-005 | hours >= 10 true | 10.00 | 12 | 8.00
            R12-BC-006 | hours >= 5 true | 10.00 | 7 | 9.00
            R12-BC-007 | Both false | 10.00 | 2 | 10.00
            """)
    void durationDiscountBranchCoverage(String id, String condition, BigDecimal fee, int hours, String expected) {
        String input = "fee=" + fee + ", hours=" + hours;
        verify(id, condition, input, expected, () -> pricing.applyDiscount(fee, hours));
    }

    @DisplayName("R13 Late Penalty - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R13-SC-001 | Grace return | 10 | 0.00
            R13-SC-002 | Penalty with extra hours | 90 | 3.50
            R13-SC-003 | Rule violation statement | -1 | Error: Late minutes cannot be negative
            """)
    void latePenaltyStatementCoverage(String id, String condition, int late, String expected) {
        String input = "minutesLate=" + late;
        verify(id, condition, input, expected, () -> pricing.latePenalty(late));
    }

    @DisplayName("R13 Late Penalty - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R13-BC-001 | late >= 0 false | -1 | Error: Late minutes cannot be negative
            R13-BC-002 | late <= 15 true | 10 | 0.00
            R13-BC-003 | late > 60 false | 30 | 2.00
            R13-BC-004 | late > 60 true | 90 | 3.50
            """)
    void latePenaltyBranchCoverage(String id, String condition, int late, String expected) {
        String input = "minutesLate=" + late;
        verify(id, condition, input, expected, () -> pricing.latePenalty(late));
    }

    @DisplayName("R14 Payment Amount Validation - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R14-SC-001 | All statements | 10.00 | 20.00 | 10.00
            R14-SC-002 | Rule violation statement | 10.00 | 4.00 | Error: Insufficient payment
            """)
    void paymentAmountValidationStatementCoverage(String id, String condition, BigDecimal due, BigDecimal paid, String expected) {
        String input = "amountDue=" + due + ", amountPaid=" + paid;
        verify(id, condition, input, expected, () -> pricing.validatePayment(due, paid));
    }

    @DisplayName("R14 Payment Amount Validation - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R14-BC-001 | due != null false |  | 1.00 | Error: Amount due must be positive
            R14-BC-002 | due > 0 false | 0 | 1.00 | Error: Amount due must be positive
            R14-BC-003 | paid != null false | 10.00 |  | Error: Payment amount is required
            R14-BC-004 | decimals false | 10.00 | 10.005 | Error: Use at most two decimal places
            R14-BC-005 | paid <= 500 false | 10.00 | 501.00 | Error: Maximum payment is 500.00 JOD
            R14-BC-006 | paid >= due false | 10.00 | 9.00 | Error: Insufficient payment
            R14-BC-007 | All true | 10.00 | 10.00 | 0.00
            """)
    void paymentAmountValidationBranchCoverage(String id, String condition, BigDecimal due, BigDecimal paid, String expected) {
        String input = "amountDue=" + due + ", amountPaid=" + paid;
        verify(id, condition, input, expected, () -> pricing.validatePayment(due, paid));
    }

    @DisplayName("R15 Cancellation and Refund - statement coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R15-SC-001 | Full refund return | CONFIRMED | 20.00 | 2000 | 20.00
            R15-SC-002 | Half refund return | CONFIRMED | 20.00 | 500 | 10.00
            R15-SC-003 | No refund return | CONFIRMED | 20.00 | 60 | 0.00
            R15-SC-004 | Rule violation statement | CANCELLED | 20.00 | 60 | Error: Only a confirmed reservation can be cancelled
            """)
    void cancellationAndRefundStatementCoverage(String id, String condition, ReservationStatus status, BigDecimal paid, long before, String expected) {
        String input = "status=" + status + ", paid=" + paid + ", minutesBeforeStart=" + before;
        verify(id, condition, input, expected, () -> pricing.cancellationRefund(status, paid, before));
    }

    @DisplayName("R15 Cancellation and Refund - branch coverage")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R15-BC-001 | status is CONFIRMED false | CANCELLED | 20.00 | 60 | Error: Only a confirmed reservation can be cancelled
            R15-BC-002 | paid != null false | CONFIRMED |  | 60 | Error: Paid amount cannot be negative
            R15-BC-003 | paid >= 0 false | CONFIRMED | -1.00 | 60 | Error: Paid amount cannot be negative
            R15-BC-004 | before > 0 false | CONFIRMED | 20.00 | 0 | Error: Cannot cancel after the start time
            R15-BC-005 | before >= 1440 true | CONFIRMED | 20.00 | 2000 | 20.00
            R15-BC-006 | before >= 120 true | CONFIRMED | 20.00 | 500 | 10.00
            R15-BC-007 | Both false | CONFIRMED | 20.00 | 60 | 0.00
            """)
    void cancellationAndRefundBranchCoverage(String id, String condition, ReservationStatus status, BigDecimal paid, long before, String expected) {
        String input = "status=" + status + ", paid=" + paid + ", minutesBeforeStart=" + before;
        verify(id, condition, input, expected, () -> pricing.cancellationRefund(status, paid, before));
    }
}
