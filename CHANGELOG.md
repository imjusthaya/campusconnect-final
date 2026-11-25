# CampusConnect release notes

The newest version is first. The version also shows in the footer of the program. Evidence numbers (E-xxx) point to the screenshots in the evidence log.

## Coming next

Not released yet.

- **Footer:** show "Version 1.2.3" (set `APP_VERSION` in `ui/Theme.java`, then Clean and Build).
- **Sample data:** replace the real classmates' names and student numbers in the built-in sample data with made-up ones.
- [Add any other fixes from the team's final testing, with the test number.]

## CampusConnect 1.2.3

24 November 2026

The light and dark mode switch moved to Settings, the rules window has a clearer layout, and there is now a user guide.

### Changes

- **Settings:** the Light mode / Dark mode button is no longer in the top bar. It is now under Settings (the gear at the bottom of the sidebar).
- **Help > Rules in effect:** now shown in cards with tables, numbered steps and colored outcomes, instead of plain text.

### New

- **Help > User guide:** step-by-step help for each screen, with a short "if something looks wrong" section. It stays open while you use the program.

## CampusConnect 1.2.2

23 November 2026

Submitting a request now tells you when the priority is not valid.

### Fixes

- **New Request:** typing 0, 6 or text such as "abc" in Priority used to save the ticket anyway, using the old priority number. A warning now appears and nothing is saved.
- Found by Bea in tests CC-T10, CC-T11 and CC-T12.

## CampusConnect 1.2.1

19 November 2026

The dark mode background is now a neutral near-black.

### Changes

- **Dark mode:** the background is #171719, with matching neutral cards, lines, table stripes, header and footer.
- The green sidebar, selection colour and buttons stay the same.

## CampusConnect 1.2.0

17 November 2026

Light and dark mode, an app icon and ready-made sample data.

### New

- **Light and dark mode:** a button in the top bar switches between them, and the program remembers your choice.
- **App icon:** shown on the window, the task bar and the sidebar, with a light and a dark version.
- **Sample data:** `seed_data.sql` adds 12 students and 20 service requests, all with made-up names.

Evidence: E-027, E-030, E-031, E-033, E-035.

## CampusConnect 1.1.0

17 November 2026

CampusConnect now keeps its data in a MariaDB database, so requests are still there after you close the program.

### New

- **Database storage:** all data is saved through JDBC (`JdbcRequestRepository`). The in-memory version stays for tests and as a temporary fallback.
- **Setup:** `DbConfig` reads your own `db.properties` file, which is never stored in Git. A cleaned `schema.sql` creates the database and tables with foreign keys and CHECK rules.
- **Safety:** SQL is parameterized, and submitting a request and Process Next run as transactions with affected-row checks.
- **Start-up check:** if the database cannot be reached, the window title says TEMPORARY memory.
- **Test tools:** `DbCheck` checks the connection, and `DbTestRunner` runs 11 tests against the real database.

### Fixes

- **Database stopped:** you now see a readable message, and the program recovers without a restart once the database is started again.

Evidence: E-022 to E-024, E-026.

## CampusConnect 1.0.0

13 November 2026

CampusConnect was redesigned into layers with new screens.

### New

- **Layers:** model, exception, repository, service and ui.
- **Screens:** Dashboard, Requests, New Request and Summary.

### Changes

- All data is kept in memory, so it is lost when the program closes.
- 53 source files. ServiceTestRunner passes 30 tests and TSA2TestRunner passes 7.

Evidence: E-019 to E-021.

## CampusConnect 0.3.0

6 November 2026

Swing screens were added (42 source files). ServiceTestRunner passes 30 tests and the TSA2 regression passes 7.

Evidence: E-010 to E-012.

## CampusConnect 0.2.0

6 November 2026

The TSA2 build with ServiceTests and the TSA2 regression (7 passed).

Evidence: E-004 to E-006.

## CampusConnect 0.1.0

[Date]

[TSA1 starting version: fill in from the TSA1 submission. The starting version in the repository is still an empty `main`.]

[Add TSA3 and TSA4 changes here when they are assessed.]
