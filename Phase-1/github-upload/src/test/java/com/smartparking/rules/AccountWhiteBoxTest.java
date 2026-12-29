package com.smartparking.rules;

import com.smartparking.support.TableTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** White-box tests: statement and branch coverage. */
class AccountWhiteBoxTest extends TableTest {
    private final AccountRules account = new AccountRules();

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R01-SC-001 | All statements on the success path | Sara Ali | sara@just.edu.jo | 25 | false | Registration successful
            R01-SC-002 | Rule violation statement | Al | sara@just.edu.jo | 25 | false | Error: Full name must be 3-40 characters
            """)
    void r01StatementCoverage(String id, String condition, String name, String email, int age, boolean taken, String expected) {
        String input = "name=" + q(name) + ", email=" + q(email) + ", age=" + age + ", emailTaken=" + taken;
        verify(id, condition, input, expected, () -> account.register(name, email, age, taken));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R01-BC-001 | name != null is false |  | a@b.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-BC-002 | length >= 3 is false | Al | a@b.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-BC-003 | length <= 40 is false | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | a@b.jo | 25 | false | Error: Full name must be 3-40 characters
            R01-BC-004 | email != null is false | Sara Ali |  | 25 | false | Error: Invalid email format
            R01-BC-005 | email pattern is false | Sara Ali | bad | 25 | false | Error: Invalid email format
            R01-BC-006 | age >= 18 is false | Sara Ali | a@b.jo | 17 | false | Error: Age must be between 18 and 90
            R01-BC-007 | age <= 90 is false | Sara Ali | a@b.jo | 91 | false | Error: Age must be between 18 and 90
            R01-BC-008 | !emailTaken is false | Sara Ali | a@b.jo | 25 | true | Error: Email already registered
            R01-BC-009 | All conditions true | Sara Ali | a@b.jo | 25 | false | Registration successful
            """)
    void r01BranchCoverage(String id, String condition, String name, String email, int age, boolean taken, String expected) {
        String input = "name=" + q(name) + ", email=" + q(email) + ", age=" + age + ", emailTaken=" + taken;
        verify(id, condition, input, expected, () -> account.register(name, email, age, taken));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R02-SC-001 | Locked return | 3 | 5 | true | Account is locked (failed attempts = 3)
            R02-SC-002 | Success return | 0 | -1 | true | Login successful (failed attempts = 0)
            R02-SC-003 | Lock return | 2 | -1 | false | Account locked for 15 minutes (failed attempts = 3)
            R02-SC-004 | Wrong password return | 0 | -1 | false | Invalid email or password (failed attempts = 1)
            """)
    void r02StatementCoverage(String id, String condition, int attempts, long sinceLock, boolean correct, String expected) {
        String input = "failedAttempts=" + attempts + ", minutesSinceLock=" + sinceLock + ", passwordCorrect=" + correct;
        verify(id, condition, input, expected, () -> show(account.login(attempts, sinceLock, correct)));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R02-BC-001 | sinceLock >= 0 is false | 0 | -1 | true | Login successful (failed attempts = 0)
            R02-BC-002 | Locked: both conditions true | 3 | 5 | false | Account is locked (failed attempts = 3)
            R02-BC-003 | sinceLock < 15 is false | 3 | 20 | false | Invalid email or password (failed attempts = 1)
            R02-BC-004 | passwordCorrect false, attempts >= 3 | 2 | -1 | false | Account locked for 15 minutes (failed attempts = 3)
            R02-BC-005 | attempts >= 3 is false | 0 | -1 | false | Invalid email or password (failed attempts = 1)
            """)
    void r02BranchCoverage(String id, String condition, int attempts, long sinceLock, boolean correct, String expected) {
        String input = "failedAttempts=" + attempts + ", minutesSinceLock=" + sinceLock + ", passwordCorrect=" + correct;
        verify(id, condition, input, expected, () -> show(account.login(attempts, sinceLock, correct)));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R03-SC-001 | Success path and password policy | true | Old12345 | New12345 | Password changed
            R03-SC-002 | Rule violation statement | false | Old12345 | New12345 | Error: Current password is incorrect
            """)
    void r03StatementCoverage(String id, String condition, boolean currentOk, String current, String next, String expected) {
        String input = "currentCorrect=" + currentOk + ", current=" + q(current) + ", new=" + q(next);
        verify(id, condition, input, expected, () -> account.changePassword(currentOk, current, next));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R03-BC-001 | currentCorrect false | false | Old12345 | New12345 | Error: Current password is incorrect
            R03-BC-002 | password != null false | true | Old12345 |  | Error: Password must be 8-20 characters
            R03-BC-003 | length >= 8 false | true | Old12345 | ab1 | Error: Password must be 8-20 characters
            R03-BC-004 | length <= 20 false | true | Old12345 | a1a1a1a1a1a1a1a1a1a1a1 | Error: Password must be 8-20 characters
            R03-BC-005 | contains letter false | true | Old12345 | 12345678 | Error: Password must contain a letter and a digit
            R03-BC-006 | contains digit false | true | Old12345 | abcdefgh | Error: Password must contain a letter and a digit
            R03-BC-007 | differs from current false | true | Old12345 | Old12345 | Error: New password must differ from the current one
            R03-BC-008 | All conditions true | true | Old12345 | New12345 | Password changed
            """)
    void r03BranchCoverage(String id, String condition, boolean currentOk, String current, String next, String expected) {
        String input = "currentCorrect=" + currentOk + ", current=" + q(current) + ", new=" + q(next);
        verify(id, condition, input, expected, () -> account.changePassword(currentOk, current, next));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R04-SC-001 | Success path | 12-34567 | 2020 | 0 | false | Vehicle registered
            R04-SC-002 | Rule violation statement | x | 2020 | 0 | false | Error: Plate must look like 12-34567
            """)
    void r04StatementCoverage(String id, String condition, String plate, int year, int owned, boolean taken, String expected) {
        String input = "plate=" + q(plate) + ", year=" + year + ", ownedVehicles=" + owned + ", plateTaken=" + taken;
        verify(id, condition, input, expected, () -> account.registerVehicle(plate, year, owned, taken));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R04-BC-001 | plate != null false |  | 2020 | 0 | false | Error: Plate must look like 12-34567
            R04-BC-002 | plate pattern false | x | 2020 | 0 | false | Error: Plate must look like 12-34567
            R04-BC-003 | year >= 1980 false | 12-34567 | 1979 | 0 | false | Error: Model year must be between 1980 and 2027
            R04-BC-004 | year <= 2027 false | 12-34567 | 2028 | 0 | false | Error: Model year must be between 1980 and 2027
            R04-BC-005 | owned < 5 false | 12-34567 | 2020 | 5 | false | Error: Vehicle limit reached (5)
            R04-BC-006 | !plateTaken false | 12-34567 | 2020 | 0 | true | Error: Plate already registered
            R04-BC-007 | All conditions true | 12-34567 | 2020 | 0 | false | Vehicle registered
            """)
    void r04BranchCoverage(String id, String condition, String plate, int year, int owned, boolean taken, String expected) {
        String input = "plate=" + q(plate) + ", year=" + year + ", ownedVehicles=" + owned + ", plateTaken=" + taken;
        verify(id, condition, input, expected, () -> account.registerVehicle(plate, year, owned, taken));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R05-SC-001 | Return COMPACT | 130 | COMPACT
            R05-SC-002 | Return STANDARD | 180 | STANDARD
            R05-SC-003 | Return LARGE | 230 | LARGE
            """)
    void r05StatementCoverage(String id, String condition, int height, String expected) {
        String input = "heightCm=" + height;
        verify(id, condition, input, expected, () -> account.classifyVehicle(height));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            R05-BC-001 | height >= 100 false | 99 | Error: Vehicle height must be between 100 and 250 cm
            R05-BC-002 | height <= 250 false | 251 | Error: Vehicle height must be between 100 and 250 cm
            R05-BC-003 | height <= 160 true | 130 | COMPACT
            R05-BC-004 | height <= 200 true | 180 | STANDARD
            R05-BC-005 | height <= 200 false | 230 | LARGE
            """)
    void r05BranchCoverage(String id, String condition, int height, String expected) {
        String input = "heightCm=" + height;
        verify(id, condition, input, expected, () -> account.classifyVehicle(height));
    }
}
