package com.smartparking.service;

import com.smartparking.db.Database;
import com.smartparking.model.Spot;
import com.smartparking.model.SpotSize;
import com.smartparking.model.User;
import com.smartparking.rules.AdminRules;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Spots, floor capacity, rates and maintenance. */
public class AdminService {
    private final Database db;
    private final Clock clock;
    private final AdminRules rules = new AdminRules();

    public AdminService(Database db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    public List<Spot> spots() {
        return db.query("SELECT * FROM spots ORDER BY code", row -> new Spot(row.getInt("id"),
                row.getString("code"), row.getInt("floor"), SpotSize.valueOf(row.getString("size"))));
    }

    public String addSpot(User actor, int floor, int number, SpotSize size) {
        String wanted = String.format("F%d-%02d", floor, number);
        boolean exists = db.number("SELECT COUNT(*) FROM spots WHERE code = ?", wanted) > 0;
        int onFloor = db.number("SELECT COUNT(*) FROM spots WHERE floor = ?", floor);
        List<Integer> capacity = db.query("SELECT capacity FROM floors WHERE floor = ?",
                row -> row.getInt(1), floor);
        int limit = capacity.isEmpty() ? 20 : capacity.get(0);
        String code = rules.addSpot(actor.role(), floor, number, exists, onFloor, limit);
        db.update("INSERT OR IGNORE INTO floors VALUES (?, ?)", floor, limit);
        db.update("INSERT INTO spots(code, floor, size) VALUES (?,?,?)", code, floor, size.name());
        return "Spot " + code + " added";
    }

    public String updateRate(User actor, SpotSize size, BigDecimal rate) {
        String message = rules.updateRate(actor.role(), rate);
        db.update("UPDATE rates SET hourly = ? WHERE size = ?", rate.toPlainString(), size.name());
        return message;
    }

    public String setCapacity(User actor, int floor, int capacity) {
        int existing = db.number("SELECT COUNT(*) FROM spots WHERE floor = ?", floor);
        String message = rules.setFloorCapacity(actor.role(), capacity, existing);
        db.update("INSERT OR REPLACE INTO floors VALUES (?, ?)", floor, capacity);
        return message;
    }

    public String scheduleMaintenance(User actor, Spot spot, int hours) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<LocalDateTime[]> booked = db.query("SELECT start, minutes FROM reservations WHERE spot_id = ?"
                + " AND status IN ('CONFIRMED','CHECKED_IN')", row -> {
                    LocalDateTime from = LocalDateTime.parse(row.getString(1));
                    return new LocalDateTime[] {from, from.plusMinutes(row.getInt(2))};
                }, spot.id());
        boolean busy = booked.stream().anyMatch(
                b -> b[0].isBefore(now.plusHours(hours)) && b[1].isAfter(now));
        LocalDateTime until = rules.scheduleMaintenance(actor.role(), now, hours, busy);
        db.update("UPDATE spots SET maintenance_until = ? WHERE id = ?", until.toString(), spot.id());
        return "Maintenance scheduled until " + until.withNano(0);
    }
}
