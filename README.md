# Smart Parking Management System

SE430 Software Testing project, Fall 2026. A parking reservation desktop application.
Java 17, Swing, SQLite, Maven, JUnit 5, JaCoCo.

Team: Dara Obaidat, Hind Baniali, Shaimaa Elfadly, Mays Alqudah.
Instructor: Dr. Raed Shatnawi.
## Final Project Report

The complete report includes all 20 BDD requirements, black-box and white-box test cases, and code coverage results.

[View Final Project Report (PDF)](docs/SE430_Final_Report.pdf)

## How to run

- Application: `mvn compile exec:java` (or run `com.smartparking.App` in IntelliJ).
  On the first run, create the administrator account.
- Tests: `mvn verify`
- Coverage report (created by `mvn verify`): `target/site/jacoco/index.html`

## Project structure

| Folder | Content |
|---|---|
| `docs/` | Project reports (proposal, requirements, test tables, final report) |
| `features/` | The 20 requirements (R01-R20) written in Gherkin |
| `src/main/java/com/smartparking/ui` | Swing screens |
| `src/main/java/com/smartparking/service` | Application services |
| `src/main/java/com/smartparking/rules` | Business rules of R01-R20 |
| `src/main/java/com/smartparking/model` | Data classes |
| `src/main/java/com/smartparking/db` | SQLite database access |
| `src/test/java/com/smartparking` | All tests |

## Tests

| Test files | What they test |
|---|---|
| `rules/*BlackBoxTest` | Equivalence partitioning and boundary values |
| `rules/*WhiteBoxTest` | Statement and branch coverage |
| `service/ServiceTest` | Services with a temporary database |
| `JUnitFeaturesTest` | Demonstration of JUnit 5 features |

| Rule tests | Requirements |
|---|---|
| `Account...` | R01-R05 |
| `Reservation...` | R06-R10 |
| `Pricing...` | R11-R15 |
| `Admin...` | R16-R20 |

Each table case has an ID, for example `R01-BVA-002`: requirement R01, boundary value analysis, case 2.
