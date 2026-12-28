package com.smartparking.service;

import com.smartparking.db.Database;
import com.smartparking.model.Reservation;
import com.smartparking.model.ReservationStatus;
import com.smartparking.model.Spot;
import com.smartparking.model.SpotSize;
import com.smartparking.model.TimeSlot;
import com.smartparking.model.User;
import com.smartparking.model.Vehicle;
import com.smartparking.rules.AdminRules;
import com.smartparking.rules.PricingRules;
import com.smartparking.rules.ReservationRules;
import com.smartparking.rules.RuleException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Searching, booking, extending, checking in and out, and cancelling. Payments are simulated. */
public class ReservationService {
    private final Database db;
    private final Clock clock;
    private final ReservationRules rules = new ReservationRules();
    private final PricingRules pricing = new PricingRules();
    private final AdminRules limits = new AdminRules();

    public ReservationService(Database db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    public List<Spot> availableSpots(SpotSize size, LocalDateTime start, int minutes) {
        rules.validateDuration(minutes);
        TimeSlot requested = new TimeSlot(start, start.plusMinutes(minutes));
        List<Spot> free = new ArrayList<>();
        for (Spot spot : db.query("SELECT * FROM spots WHERE size = ? ORDER BY code", row -> new Spot(
                row.getInt("id"), row.getString("code"), row.getInt("floor"),
                SpotSize.valueOf(row.getString("size"))), size.name())) {
            if (isFree(spot.id(), requested, 0)) {
                free.add(spot);
            }
        }
        return free;
    }

    private boolean isFree(int spotId, TimeSlot requested, int ignoredReservation) {
        String until = db.query("SELECT maintenance_until FROM spots WHERE id = ?",
                row -> row.getString(1), spotId).get(0);
        boolean maintenance = until != null && LocalDateTime.parse(until).isAfter(requested.start());
        List<TimeSlot> booked = db.query("SELECT start, minutes FROM reservations WHERE spot_id = ?"
                + " AND id <> ? AND status IN ('CONFIRMED','CHECKED_IN')", row -> {
                    LocalDateTime from = LocalDateTime.parse(row.getString(1));
                    return new TimeSlot(from, from.plusMinutes(row.getInt(2)));
                }, spotId, ignoredReservation);
        try {
            rules.checkAvailability(maintenance, booked, requested);
            return true;
        } catch (RuleException notAvailable) {
            return false;
        }
    }

    /** Price for a size and duration after the duration discount. */
    public BigDecimal quote(SpotSize size, int minutes) {
        rules.validateDuration(minutes);
        BigDecimal rate = new BigDecimal(db.query("SELECT hourly FROM rates WHERE size = ?",
                row -> row.getString(1), size.name()).get(0));
        return pricing.applyDiscount(pricing.calculateFee(minutes, rate), (minutes + 59) / 60);
    }

    public String reserve(User user, Vehicle vehicle, Spot spot, LocalDateTime start, int minutes,
                          BigDecimal payment) {
        LocalDateTime now = LocalDateTime.now(clock);
        limits.checkDailyLimit(db.number("SELECT COUNT(*) FROM reservations WHERE user_id = ? AND created_on = ?",
                user.id(), now.toLocalDate().toString()));
        if (vehicle.size() != spot.size()) {
            throw new RuleException("Spot size does not match the vehicle");
        }
        boolean free = isFree(spot.id(), new TimeSlot(start, start.plusMinutes(minutes)), 0);
        String message = rules.createReservation(now, start, minutes, free);
        BigDecimal due = quote(spot.size(), minutes);
        BigDecimal change = pricing.validatePayment(due, payment);
        db.update("INSERT INTO reservations(user_id, vehicle_id, spot_id, start, minutes, status, paid, created_on)"
                        + " VALUES (?,?,?,?,?,?,?,?)", user.id(), vehicle.id(), spot.id(), start.toString(), minutes,
                ReservationStatus.CONFIRMED.name(), due.toPlainString(), now.toLocalDate().toString());
        return message + ". Paid " + due + " JOD, change " + change + " JOD";
    }

    public String extend(int reservationId, int extraMinutes, BigDecimal payment) {
        Reservation current = find(reservationId);
        boolean free = extraMinutes > 0 && isFree(current.spotId(),
                new TimeSlot(current.end(), current.end().plusMinutes(extraMinutes)), reservationId);
        int total = rules.extendReservation(current.status(), current.minutes(), extraMinutes, free);
        SpotSize size = SpotSize.valueOf(db.query("SELECT size FROM spots WHERE id = ?",
                row -> row.getString(1), current.spotId()).get(0));
        BigDecimal newPrice = quote(size, total);
        BigDecimal due = newPrice.subtract(current.paid());
        if (due.signum() > 0) {
            pricing.validatePayment(due, payment);
        }
        db.update("UPDATE reservations SET minutes = ?, paid = ? WHERE id = ?",
                total, newPrice.max(current.paid()).toPlainString(), reservationId);
        return "Reservation extended to " + total + " minutes. Extra charge " + due.max(BigDecimal.ZERO) + " JOD";
    }

    public String checkIn(int reservationId) {
        Reservation current = find(reservationId);
        long fromStart = Duration.between(current.start(), LocalDateTime.now(clock)).toMinutes();
        String message = rules.checkIn(current.status(), fromStart);
        setStatus(reservationId, ReservationStatus.CHECKED_IN);
        return message;
    }

    public String checkOut(int reservationId) {
        Reservation current = find(reservationId);
        if (current.status() != ReservationStatus.CHECKED_IN) {
            throw new RuleException("Check in first");
        }
        long late = Math.max(0, Duration.between(current.end(), LocalDateTime.now(clock)).toMinutes());
        BigDecimal penalty = pricing.latePenalty((int) late);
        db.update("UPDATE reservations SET penalty = ? WHERE id = ?", penalty.toPlainString(), reservationId);
        setStatus(reservationId, ReservationStatus.COMPLETED);
        return "Checked out. Late penalty " + penalty + " JOD";
    }

    public String cancel(int reservationId) {
        Reservation current = find(reservationId);
        long before = Duration.between(LocalDateTime.now(clock), current.start()).toMinutes();
        BigDecimal refund = pricing.cancellationRefund(current.status(), current.paid(), before);
        db.update("UPDATE reservations SET refund = ? WHERE id = ?", refund.toPlainString(), reservationId);
        setStatus(reservationId, ReservationStatus.CANCELLED);
        return "Reservation cancelled. Refund " + refund + " JOD";
    }

    public List<Reservation> reservations(User user) {
        return db.query(select() + " WHERE r.user_id = ? ORDER BY r.id", this::map, user.id());
    }

    private Reservation find(int id) {
        List<Reservation> found = db.query(select() + " WHERE r.id = ?", this::map, id);
        if (found.isEmpty()) {
            throw new RuleException("Reservation not found");
        }
        return found.get(0);
    }

    private static String select() {
        return "SELECT r.*, s.code FROM reservations r JOIN spots s ON s.id = r.spot_id";
    }

    private Reservation map(java.sql.ResultSet row) throws java.sql.SQLException {
        return new Reservation(row.getInt("id"), row.getInt("user_id"), row.getString("code"),
                row.getInt("spot_id"), LocalDateTime.parse(row.getString("start")), row.getInt("minutes"),
                ReservationStatus.valueOf(row.getString("status")), new BigDecimal(row.getString("paid")));
    }

    private void setStatus(int id, ReservationStatus status) {
        db.update("UPDATE reservations SET status = ? WHERE id = ?", status.name(), id);
    }
}
