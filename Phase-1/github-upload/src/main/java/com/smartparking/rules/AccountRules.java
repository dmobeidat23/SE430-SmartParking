package com.smartparking.rules;

import static com.smartparking.rules.RuleException.require;

import com.smartparking.model.SpotSize;

/** Requirements R01 to R05: accounts and vehicles. */
public class AccountRules {
    public static final int MAX_ATTEMPTS = 3;
    public static final int LOCK_MINUTES = 15;
    public static final int MAX_VEHICLES = 5;

    /** Result of a login attempt and the new failed-attempt counter. */
    public record LoginOutcome(String message, int failedAttempts) { }

    /** R01 */
    public String register(String fullName, String email, int age, boolean emailTaken) {
        require(fullName != null && fullName.trim().length() >= 3 && fullName.trim().length() <= 40,
                "Full name must be 3-40 characters");
        require(email != null && email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"),
                "Invalid email format");
        require(age >= 18 && age <= 90, "Age must be between 18 and 90");
        require(!emailTaken, "Email already registered");
        return "Registration successful";
    }

    /** R02. minutesSinceLock is -1 when the account has never been locked. */
    public LoginOutcome login(int failedAttempts, long minutesSinceLock, boolean passwordCorrect) {
        if (minutesSinceLock >= 0 && minutesSinceLock < LOCK_MINUTES) {
            return new LoginOutcome("Account is locked", failedAttempts);
        }
        if (passwordCorrect) {
            return new LoginOutcome("Login successful", 0);
        }
        int previous = minutesSinceLock >= LOCK_MINUTES ? 0 : failedAttempts;
        int attempts = previous + 1;
        if (attempts >= MAX_ATTEMPTS) {
            return new LoginOutcome("Account locked for 15 minutes", attempts);
        }
        return new LoginOutcome("Invalid email or password", attempts);
    }

    /** R03 */
    public String changePassword(boolean currentCorrect, String currentPassword, String newPassword) {
        require(currentCorrect, "Current password is incorrect");
        checkPasswordPolicy(newPassword);
        require(!newPassword.equals(currentPassword), "New password must differ from the current one");
        return "Password changed";
    }

    /** Part of R03, also used at registration. */
    public void checkPasswordPolicy(String password) {
        require(password != null && password.length() >= 8 && password.length() <= 20,
                "Password must be 8-20 characters");
        require(password.matches(".*[A-Za-z].*") && password.matches(".*\\d.*"),
                "Password must contain a letter and a digit");
    }

    /** R04 */
    public String registerVehicle(String plate, int modelYear, int ownedVehicles, boolean plateTaken) {
        require(plate != null && plate.matches("\\d{2}-\\d{3,5}"), "Plate must look like 12-34567");
        require(modelYear >= 1980 && modelYear <= 2027, "Model year must be between 1980 and 2027");
        require(ownedVehicles < MAX_VEHICLES, "Vehicle limit reached (5)");
        require(!plateTaken, "Plate already registered");
        return "Vehicle registered";
    }

    /** R05 */
    public SpotSize classifyVehicle(int heightCm) {
        require(heightCm >= 100 && heightCm <= 250, "Vehicle height must be between 100 and 250 cm");
        if (heightCm <= 160) {
            return SpotSize.COMPACT;
        }
        if (heightCm <= 200) {
            return SpotSize.STANDARD;
        }
        return SpotSize.LARGE;
    }
}
