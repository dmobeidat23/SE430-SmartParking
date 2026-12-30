package com.smartparking.rules;

import com.smartparking.support.TableTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Black-box tests: equivalence partitioning and 2-value boundary value analysis. */
@DisplayName("Account rules - black-box tests")
class AccountBlackBoxTest extends TableTest {
    private final AccountRules account = new AccountRules();

    @DisplayName("R01 User Registration - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R01-EP-001 | All inputs valid | Sara Ali | sara@just.edu.jo | 25 | false | Registration successful
            R01-EP-002 | Name shorter than 3 | Al | sara@just.edu.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-EP-003 | Name longer than 40 | Abdulrahman Mohammad Abdullah Alkhawaldeh Jr | sara@just.edu.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-EP-004 | Name missing (null) |  | sara@just.edu.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-EP-005 | Name blank | '   ' | sara@just.edu.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-EP-006 | Email without @ | Sara Ali | sara.just.edu.jo | 25 | false | Error: Invalid email format
            R01-EP-007 | Email empty | Sara Ali | '' | 25 | false | Error: Invalid email format
            R01-EP-008 | Age below range | Sara Ali | sara@just.edu.jo | 10 | false | Error: Age must be between 18 and 90
            R01-EP-009 | Age above range | Sara Ali | sara@just.edu.jo | 120 | false | Error: Age must be between 18 and 90
            R01-EP-010 | Email already registered | Sara Ali | sara@just.edu.jo | 25 | true | Error: Email already registered
            """)
    void userRegistrationEquivalencePartitioning(String id, String condition, String name, String email, int age, boolean taken, String expected) {
        String input = "name=" + q(name) + ", email=" + q(email) + ", age=" + age + ", emailTaken=" + taken;
        verify(id, condition, input, expected, () -> account.register(name, email, age, taken));
    }

    @DisplayName("R01 User Registration - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R01-BVA-001 | Name length 2 (below minimum) | Al | a@b.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-BVA-002 | Name length 3 (minimum) | Ali | a@b.jo | 25 | false | Registration successful
            R01-BVA-003 | Name length 40 (maximum) | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | a@b.jo | 25 | false | Registration successful
            R01-BVA-004 | Name length 41 (above maximum) | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | a@b.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-BVA-005 | Age 17 | Sara Ali | a@b.jo | 17 | false | Error: Age must be between 18 and 90
            R01-BVA-006 | Age 18 | Sara Ali | a@b.jo | 18 | false | Registration successful
            R01-BVA-007 | Age 90 | Sara Ali | a@b.jo | 90 | false | Registration successful
            R01-BVA-008 | Age 91 | Sara Ali | a@b.jo | 91 | false | Error: Age must be between 18 and 90
            """)
    void userRegistrationBoundaryValues(String id, String condition, String name, String email, int age, boolean taken, String expected) {
        String input = "name=" + q(name) + ", email=" + q(email) + ", age=" + age + ", emailTaken=" + taken;
        verify(id, condition, input, expected, () -> account.register(name, email, age, taken));
    }

    @DisplayName("R02 User Login with Lockout - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R02-EP-001 | Correct password | 0 | -1 | true | Login successful (failed attempts = 0)
            R02-EP-002 | Wrong password | 0 | -1 | false | Invalid email or password (failed attempts = 1)
            R02-EP-003 | Third wrong password | 2 | -1 | false | Account locked for 15 minutes (failed attempts = 3)
            R02-EP-004 | Lock still active | 3 | 5 | true | Account is locked (failed attempts = 3)
            R02-EP-005 | Lock expired, correct password | 3 | 60 | true | Login successful (failed attempts = 0)
            R02-EP-006 | Lock expired, wrong password | 3 | 60 | false | Invalid email or password (failed attempts = 1)
            """)
    void userLoginWithLockoutEquivalencePartitioning(String id, String condition, int attempts, long sinceLock, boolean correct, String expected) {
        String input = "failedAttempts=" + attempts + ", minutesSinceLock=" + sinceLock + ", passwordCorrect=" + correct;
        verify(id, condition, input, expected, () -> show(account.login(attempts, sinceLock, correct)));
    }

    @DisplayName("R02 User Login with Lockout - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R02-BVA-001 | 1 previous failure | 1 | -1 | false | Invalid email or password (failed attempts = 2)
            R02-BVA-002 | 2 previous failures (limit reached) | 2 | -1 | false | Account locked for 15 minutes (failed attempts = 3)
            R02-BVA-003 | Never locked (-1) | 0 | -1 | true | Login successful (failed attempts = 0)
            R02-BVA-004 | Just locked (0 minutes) | 3 | 0 | true | Account is locked (failed attempts = 3)
            R02-BVA-005 | 14 minutes after lock | 3 | 14 | true | Account is locked (failed attempts = 3)
            R02-BVA-006 | 15 minutes after lock | 3 | 15 | true | Login successful (failed attempts = 0)
            """)
    void userLoginWithLockoutBoundaryValues(String id, String condition, int attempts, long sinceLock, boolean correct, String expected) {
        String input = "failedAttempts=" + attempts + ", minutesSinceLock=" + sinceLock + ", passwordCorrect=" + correct;
        verify(id, condition, input, expected, () -> show(account.login(attempts, sinceLock, correct)));
    }

    @DisplayName("R03 Change Password - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R03-EP-001 | Valid new password | true | Old12345 | New12345 | Password changed
            R03-EP-002 | Current password wrong | false | Old12345 | New12345 | Error: Current password is incorrect
            R03-EP-003 | New password too short | true | Old12345 | ab1 | Error: Password must be 8-20 characters
            R03-EP-004 | New password too long | true | Old12345 | a1a1a1a1a1a1a1a1a1a1a1a1a1a1a1 | Error: Password must be 8-20 characters
            R03-EP-005 | New password missing (null) | true | Old12345 |  | Error: Password must be 8-20 characters
            R03-EP-006 | No digit | true | Old12345 | abcdefgh | Error: Password must contain a letter and a digit
            R03-EP-007 | No letter | true | Old12345 | 12345678 | Error: Password must contain a letter and a digit
            R03-EP-008 | Same as current | true | Old12345 | Old12345 | Error: New password must differ from the current one
            """)
    void changePasswordEquivalencePartitioning(String id, String condition, boolean currentOk, String current, String next, String expected) {
        String input = "currentCorrect=" + currentOk + ", current=" + q(current) + ", new=" + q(next);
        verify(id, condition, input, expected, () -> account.changePassword(currentOk, current, next));
    }

    @DisplayName("R03 Change Password - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R03-BVA-001 | Length 7 | true | Old12345 | abcde12 | Error: Password must be 8-20 characters
            R03-BVA-002 | Length 8 | true | Old12345 | abcdef12 | Password changed
            R03-BVA-003 | Length 20 | true | Old12345 | abcdefghij1234567890 | Password changed
            R03-BVA-004 | Length 21 | true | Old12345 | abcdefghij12345678901 | Error: Password must be 8-20 characters
            """)
    void changePasswordBoundaryValues(String id, String condition, boolean currentOk, String current, String next, String expected) {
        String input = "currentCorrect=" + currentOk + ", current=" + q(current) + ", new=" + q(next);
        verify(id, condition, input, expected, () -> account.changePassword(currentOk, current, next));
    }

    @DisplayName("R04 Vehicle Registration - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R04-EP-001 | All inputs valid | 12-34567 | 2020 | 1 | false | Vehicle registered
            R04-EP-002 | Plate with letters | AB-CDEF | 2020 | 1 | false | Error: Plate must look like 12-34567
            R04-EP-003 | Plate missing (null) |  | 2020 | 1 | false | Error: Plate must look like 12-34567
            R04-EP-004 | Year too old | 12-34567 | 1950 | 1 | false | Error: Model year must be between 1980 and 2027
            R04-EP-005 | Year in the far future | 12-34567 | 2040 | 1 | false | Error: Model year must be between 1980 and 2027
            R04-EP-006 | More than the limit | 12-34567 | 2020 | 8 | false | Error: Vehicle limit reached (5)
            R04-EP-007 | Plate already registered | 12-34567 | 2020 | 1 | true | Error: Plate already registered
            """)
    void vehicleRegistrationEquivalencePartitioning(String id, String condition, String plate, int year, int owned, boolean taken, String expected) {
        String input = "plate=" + q(plate) + ", year=" + year + ", ownedVehicles=" + owned + ", plateTaken=" + taken;
        verify(id, condition, input, expected, () -> account.registerVehicle(plate, year, owned, taken));
    }

    @DisplayName("R04 Vehicle Registration - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R04-BVA-001 | Year 1979 | 12-34567 | 1979 | 0 | false | Error: Model year must be between 1980 and 2027
            R04-BVA-002 | Year 1980 | 12-34567 | 1980 | 0 | false | Vehicle registered
            R04-BVA-003 | Year 2027 | 12-34567 | 2027 | 0 | false | Vehicle registered
            R04-BVA-004 | Year 2028 | 12-34567 | 2028 | 0 | false | Error: Model year must be between 1980 and 2027
            R04-BVA-005 | Owns 4 vehicles | 12-34567 | 2020 | 4 | false | Vehicle registered
            R04-BVA-006 | Owns 5 vehicles | 12-34567 | 2020 | 5 | false | Error: Vehicle limit reached (5)
            R04-BVA-007 | 2 digits after dash | 12-12 | 2020 | 0 | false | Error: Plate must look like 12-34567
            R04-BVA-008 | 3 digits after dash | 12-123 | 2020 | 0 | false | Vehicle registered
            R04-BVA-009 | 5 digits after dash | 12-12345 | 2020 | 0 | false | Vehicle registered
            R04-BVA-010 | 6 digits after dash | 12-123456 | 2020 | 0 | false | Error: Plate must look like 12-34567
            """)
    void vehicleRegistrationBoundaryValues(String id, String condition, String plate, int year, int owned, boolean taken, String expected) {
        String input = "plate=" + q(plate) + ", year=" + year + ", ownedVehicles=" + owned + ", plateTaken=" + taken;
        verify(id, condition, input, expected, () -> account.registerVehicle(plate, year, owned, taken));
    }

    @DisplayName("R05 Vehicle Size Classification - equivalence partitioning")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R05-EP-001 | Below range | 60 | Error: Vehicle height must be between 100 and 250 cm
            R05-EP-002 | Compact class | 130 | COMPACT
            R05-EP-003 | Standard class | 180 | STANDARD
            R05-EP-004 | Large class | 230 | LARGE
            R05-EP-005 | Above range | 320 | Error: Vehicle height must be between 100 and 250 cm
            """)
    void vehicleSizeClassificationEquivalencePartitioning(String id, String condition, int height, String expected) {
        String input = "heightCm=" + height;
        verify(id, condition, input, expected, () -> account.classifyVehicle(height));
    }

    @DisplayName("R05 Vehicle Size Classification - boundary values")
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R05-BVA-001 | 99 cm | 99 | Error: Vehicle height must be between 100 and 250 cm
            R05-BVA-002 | 100 cm | 100 | COMPACT
            R05-BVA-003 | 160 cm | 160 | COMPACT
            R05-BVA-004 | 161 cm | 161 | STANDARD
            R05-BVA-005 | 200 cm | 200 | STANDARD
            R05-BVA-006 | 201 cm | 201 | LARGE
            R05-BVA-007 | 250 cm | 250 | LARGE
            R05-BVA-008 | 251 cm | 251 | Error: Vehicle height must be between 100 and 250 cm
            """)
    void vehicleSizeClassificationBoundaryValues(String id, String condition, int height, String expected) {
        String input = "heightCm=" + height;
        verify(id, condition, input, expected, () -> account.classifyVehicle(height));
    }
}
