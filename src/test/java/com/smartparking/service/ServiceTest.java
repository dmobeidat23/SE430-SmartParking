package com.smartparking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.smartparking.db.Database;
import com.smartparking.model.Role;
import com.smartparking.model.SpotSize;
import com.smartparking.model.User;
import com.smartparking.model.Vehicle;
import com.smartparking.rules.RuleException;
import com.smartparking.support.MutableClock;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Integration tests of the services with a temporary SQLite database. */
@DisplayName("Services with a temporary database")
class ServiceTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    @TempDir
    Path folder;

    private final MutableClock clock = new MutableClock(NOW);
    private Database db;
    private AccountService accounts;
    private ReservationService reservations;
    private AdminService admin;
    private User manager;
    private User customer;
    private Vehicle car;

    @BeforeEach
    void openDatabase() {
        db = new Database(folder.resolve("test.db").toString());
        accounts = new AccountService(db, clock);
        reservations = new ReservationService(db, clock);
        admin = new AdminService(db, clock);
        accounts.createFirstAdmin("Admin User", "admin@test.jo", 30, "Admin123");
        accounts.register("Sara Ali", "sara@test.jo", 25, "Sara1234");
        manager = accounts.login("admin@test.jo", "Admin123");
        customer = accounts.login("sara@test.jo", "Sara1234");
        accounts.addVehicle(customer, "12-34567", 2020, 150);
        car = accounts.vehicles(customer).get(0);
    }

    @AfterEach
    void closeDatabase() {
        db.close();
    }

    private String book(LocalDateTime start, int minutes) {
        var spot = reservations.availableSpots(SpotSize.COMPACT, start, minutes).get(0);
        return reservations.reserve(customer, car, spot, start, minutes, new BigDecimal("50"));
    }

    private int lastId() {
        var all = reservations.reservations(customer);
        return all.get(all.size() - 1).id();
    }

    @DisplayName("Registration and roles")
    @Test
    void testRegistrationAndRoles() {
        assertEquals(Role.ADMIN, manager.role());
        assertEquals(Role.CUSTOMER, customer.role());
        assertTrue(accounts.hasAdmin());
        assertThrows(RuleException.class, () -> accounts.createFirstAdmin("Other", "o@test.jo", 30, "Other123"));
        assertThrows(RuleException.class, () -> accounts.register("Sara Two", "SARA@test.jo", 25, "Sara1234"));
    }

    @DisplayName("Account is locked after three failures and opens after fifteen minutes")
    @Test
    void testAccountIsLockedAfterThreeFailuresAndOpensAfterFifteenMinutes() {
        for (int i = 0; i < 3; i++) {
            assertThrows(RuleException.class, () -> accounts.login("sara@test.jo", "wrong"));
        }
        RuleException locked = assertThrows(RuleException.class, () -> accounts.login("sara@test.jo", "Sara1234"));
        assertEquals("Account is locked", locked.getMessage());
        clock.set(NOW.plusMinutes(15));
        assertEquals("Sara Ali", accounts.login("sara@test.jo", "Sara1234").fullName());
    }

    @DisplayName("Unknown email is rejected")
    @Test
    void testUnknownEmailIsRejected() {
        assertThrows(RuleException.class, () -> accounts.login("nobody@test.jo", "Sara1234"));
    }

    @DisplayName("Changed password is stored")
    @Test
    void testChangedPasswordIsStored() {
        accounts.changePassword(customer, "Sara1234", "Newpass12");
        assertEquals(customer, accounts.login("sara@test.jo", "Newpass12"));
    }

    @DisplayName("Reserve extend and cancel")
    @Test
    void testReserveExtendAndCancel() {
        assertEquals("Reservation created. Paid 2.00 JOD, change 48.00 JOD", book(NOW.plusHours(48), 120));
        assertEquals("Reservation extended to 180 minutes. Extra charge 1.00 JOD",
                reservations.extend(lastId(), 60, new BigDecimal("5")));
        assertEquals("Reservation cancelled. Refund 3.00 JOD", reservations.cancel(lastId()));
    }

    @DisplayName("Check in and late check out")
    @Test
    void testCheckInAndLateCheckOut() {
        book(NOW.plusHours(1), 60);
        assertThrows(RuleException.class, () -> reservations.checkOut(lastId()));
        clock.set(NOW.plusHours(1));
        assertEquals("Checked in", reservations.checkIn(lastId()));
        clock.set(NOW.plusHours(2).plusMinutes(30));
        assertEquals("Checked out. Late penalty 2.00 JOD", reservations.checkOut(lastId()));
    }

    @DisplayName("Booked spot is not offered")
    @Test
    void testBookedSpotIsNotOffered() {
        LocalDateTime start = NOW.plusHours(2);
        int before = reservations.availableSpots(SpotSize.COMPACT, start, 60).size();
        book(start, 60);
        assertEquals(before - 1, reservations.availableSpots(SpotSize.COMPACT, start, 60).size());
    }

    @DisplayName("Fourth reservation of the day is rejected")
    @Test
    void testFourthReservationOfTheDayIsRejected() {
        for (int day = 1; day <= 3; day++) {
            book(NOW.plusDays(day), 60);
        }
        assertThrows(RuleException.class, () -> book(NOW.plusDays(4), 60));
    }

    @DisplayName("Wrong size and unknown reservation are rejected")
    @Test
    void testWrongSizeAndUnknownReservationAreRejected() {
        var large = reservations.availableSpots(SpotSize.LARGE, NOW.plusHours(1), 60).get(0);
        assertThrows(RuleException.class, () -> reservations.reserve(
                customer, car, large, NOW.plusHours(1), 60, new BigDecimal("50")));
        assertThrows(RuleException.class, () -> reservations.cancel(999));
    }

    @DisplayName("Administration")
    @Test
    void testAdministration() {
        assertEquals("Spot F3-01 added", admin.addSpot(manager, 3, 1, SpotSize.LARGE));
        assertEquals("Capacity updated", admin.setCapacity(manager, 1, 30));
        assertEquals("Rate updated", admin.updateRate(manager, SpotSize.COMPACT, new BigDecimal("2.00")));
        assertEquals(new BigDecimal("4.00"), reservations.quote(SpotSize.COMPACT, 120));
        assertThrows(RuleException.class, () -> admin.addSpot(customer, 1, 50, SpotSize.LARGE));
    }

    @DisplayName("Maintenance hides the spot")
    @Test
    void testMaintenanceHidesTheSpot() {
        var spot = admin.spots().get(0);
        admin.scheduleMaintenance(manager, spot, 5);
        assertTrue(reservations.availableSpots(spot.size(), NOW.plusHours(1), 60).stream()
                .noneMatch(free -> free.id() == spot.id()));
    }

    @DisplayName("Maintenance is refused for a reserved spot")
    @Test
    void testMaintenanceIsRefusedForAReservedSpot() {
        book(NOW.plusHours(2), 60);
        var reserved = admin.spots().stream()
                .filter(s -> s.code().equals(reservations.reservations(customer).get(0).spotCode()))
                .findFirst().orElseThrow();
        assertThrows(RuleException.class, () -> admin.scheduleMaintenance(manager, reserved, 5));
    }
}
