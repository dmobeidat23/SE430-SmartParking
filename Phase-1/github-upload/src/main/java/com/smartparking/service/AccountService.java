package com.smartparking.service;

import com.smartparking.db.Database;
import com.smartparking.model.Role;
import com.smartparking.model.SpotSize;
import com.smartparking.model.User;
import com.smartparking.model.Vehicle;
import com.smartparking.rules.AccountRules;
import com.smartparking.rules.RuleException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Registration, login, passwords and vehicles. */
public class AccountService {
    private final Database db;
    private final Clock clock;
    private final AccountRules rules = new AccountRules();

    public AccountService(Database db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    public boolean hasAdmin() {
        return db.number("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'") > 0;
    }

    public String register(String fullName, String email, int age, String password) {
        return create(fullName, email, age, password, Role.CUSTOMER);
    }

    /** Used once, on the first run, when no administrator exists. */
    public String createFirstAdmin(String fullName, String email, int age, String password) {
        if (hasAdmin()) {
            throw new RuleException("An administrator already exists");
        }
        return create(fullName, email, age, password, Role.ADMIN);
    }

    private String create(String fullName, String email, int age, String password, Role role) {
        boolean taken = db.number("SELECT COUNT(*) FROM users WHERE lower(email) = lower(?)", email) > 0;
        String message = rules.register(fullName, email, age, taken);
        rules.checkPasswordPolicy(password);
        db.update("INSERT INTO users(email, full_name, age, role, password_hash) VALUES (?,?,?,?,?)",
                email, fullName.trim(), age, role.name(), PasswordHasher.hash(password));
        return message;
    }

    private record Account(User user, String hash, int failedAttempts, String lockedAt) { }

    public User login(String email, String password) {
        List<Account> found = db.query("SELECT * FROM users WHERE lower(email) = lower(?)", row -> new Account(
                new User(row.getInt("id"), row.getString("email"), row.getString("full_name"),
                        Role.valueOf(row.getString("role"))),
                row.getString("password_hash"), row.getInt("failed_attempts"), row.getString("locked_at")), email);
        if (found.isEmpty()) {
            throw new RuleException("Invalid email or password");
        }
        Account account = found.get(0);
        LocalDateTime now = LocalDateTime.now(clock);
        long sinceLock = account.lockedAt() == null ? -1
                : Duration.between(LocalDateTime.parse(account.lockedAt()), now).toMinutes();
        boolean correct = PasswordHasher.matches(password, account.hash());
        AccountRules.LoginOutcome outcome = rules.login(account.failedAttempts(), sinceLock, correct);

        String lockedAt = account.lockedAt();
        if (outcome.message().equals("Account locked for 15 minutes")) {
            lockedAt = now.toString();
        } else if (!outcome.message().equals("Account is locked")) {
            lockedAt = null;
        }
        db.update("UPDATE users SET failed_attempts = ?, locked_at = ? WHERE id = ?",
                outcome.failedAttempts(), lockedAt, account.user().id());
        if (!outcome.message().equals("Login successful")) {
            throw new RuleException(outcome.message());
        }
        return account.user();
    }

    public String changePassword(User user, String currentPassword, String newPassword) {
        String stored = db.query("SELECT password_hash FROM users WHERE id = ?",
                row -> row.getString(1), user.id()).get(0);
        String message = rules.changePassword(PasswordHasher.matches(currentPassword, stored),
                currentPassword, newPassword);
        db.update("UPDATE users SET password_hash = ? WHERE id = ?", PasswordHasher.hash(newPassword), user.id());
        return message;
    }

    public String addVehicle(User user, String plate, int modelYear, int heightCm) {
        int owned = db.number("SELECT COUNT(*) FROM vehicles WHERE user_id = ?", user.id());
        boolean taken = db.number("SELECT COUNT(*) FROM vehicles WHERE plate = ?", plate) > 0;
        String message = rules.registerVehicle(plate, modelYear, owned, taken);
        SpotSize size = rules.classifyVehicle(heightCm);
        db.update("INSERT INTO vehicles(user_id, plate, model_year, height_cm, size) VALUES (?,?,?,?,?)",
                user.id(), plate, modelYear, heightCm, size.name());
        return message + " as " + size;
    }

    public List<Vehicle> vehicles(User user) {
        return db.query("SELECT * FROM vehicles WHERE user_id = ? ORDER BY id", row -> new Vehicle(
                row.getInt("id"), row.getString("plate"), row.getInt("model_year"), row.getInt("height_cm"),
                SpotSize.valueOf(row.getString("size"))), user.id());
    }
}
