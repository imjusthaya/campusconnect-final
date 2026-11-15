package campusconnect.tests;

import campusconnect.exception.RuleViolationException;
import campusconnect.exception.StorageException;
import campusconnect.exception.ValidationException;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.repository.DbConfig;
import campusconnect.repository.JdbcRequestRepository;
import campusconnect.service.ProcessResult;
import campusconnect.service.RequestService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * Database tests for CampusConnect. They run against the REAL MariaDB database named in db.properties.
 * Every student created here has an ID that starts with "ZT-", and all "ZT-" records are deleted before and
 * after the run, so your own data is not touched.
 *
 * Before running: XAMPP MySQL must be running, schema.sql must be imported, db.properties must exist.
 * Run in NetBeans: right-click DbTestRunner.java > Run File. Copy the Output text into the evidence entry.
 * (The "MySQL stopped" test with the real window is manual; see the database test steps.)
 */
public final class DbTestRunner {
    private static int passed;
    private static int failed;
    private static int skipped;
    private static DbConfig config;

    private DbTestRunner() { }

    private interface Body { void run() throws Exception; }

    /** Thrown when a test cannot run safely on the current data. */
    private static final class Skipped extends RuntimeException {
        private static final long serialVersionUID = 1L;
        Skipped(String why) { super(why); }
    }

    public static void main(String[] args) {
        try {
            config = DbConfig.load();
            new JdbcRequestRepository(config).checkConnection();
            cleanup();
        } catch (StorageException | SQLException problem) {
            System.out.println("Database tests cannot start: " + problem.getMessage());
            System.out.println("Test results: 0 passed, 1 failed.");
            return;
        }
        try {
            run("DB-1 connection works and both tables can be read", DbTestRunner::connectionWorks);
            run("DB-2 saved request is found again by a NEW repository (like a restart)", DbTestRunner::survivesNewRepository);
            run("DB-3 apostrophes, quotes and SQL-like text are stored as plain data", DbTestRunner::specialCharacters);
            run("DB-4 status changes are stored (PENDING -> IN_PROGRESS -> COMPLETED)", DbTestRunner::statusPersists);
            run("DB-5 Process Next picks the highest priority and the change is stored", DbTestRunner::processNextPersists);
            run("DB-6 delete removes the request, and its ticket number is not reused", DbTestRunner::deleteAndNoReuse);
            run("DB-7 a failed submit stores nothing, not even the new student (rollback)", DbTestRunner::rollbackStoresNothing);
            run("DB-8 same student ID with a different name is rejected", DbTestRunner::nameMismatchRejected);
            run("DB-9 text longer than the column is rejected with a clear message", DbTestRunner::tooLongRejected);
            run("DB-10 the database itself rejects bad rows (CHECK rules exist)", DbTestRunner::checkRulesExist);
            run("DB-11 unreachable server gives a friendly error and does not hang", DbTestRunner::unreachableServer);
        } finally {
            try {
                cleanup();
            } catch (SQLException | StorageException problem) {
                System.out.println("Warning: could not remove the ZT- test records: " + problem.getMessage());
            }
        }
        System.out.println();
        if (skipped > 0) System.out.println(skipped + " test(s) skipped (see the SKIP lines above).");
        System.out.println("Test results: " + passed + " passed, " + failed + " failed.");
    }

    // ------------------------------------------------------------------ tests

    private static void connectionWorks() {
        new JdbcRequestRepository(config).checkConnection();
    }

    private static void survivesNewRepository() throws Exception {
        ServiceRequest saved = service().submitRequest("ZT-1", "ZT Ana Cruz", "ENROLLMENT", 3, "ZT entrance scholarship");
        RequestService reloaded = service();   // a brand new repository and connections
        ServiceRequest found = reloaded.findByTicket(saved.getTicketNumber());
        check(found.getStudent().getName().equals("ZT Ana Cruz"), "student name found again");
        check(found.getCategory().name().equals("ENROLLMENT") && found.getPriority() == 3
                && found.getStatus() == RequestStatus.PENDING && found.estimateDays() == 3,
                "category, priority, status and the 3-day estimate found again");
    }

    private static void specialCharacters() throws Exception {
        String text = "ZT it's \"urgent\"; DROP TABLE students;--";
        ServiceRequest saved = service().submitRequest("ZT-2", "ZT Dan O'Neil", "PAYMENT", 5, text);
        ServiceRequest found = service().findByTicket(saved.getTicketNumber());
        check(found.getDescription().equals(text), "description stored exactly as typed");
        check(found.getStudent().getName().equals("ZT Dan O'Neil"), "name with apostrophe stored");
        check(!service().listStudents().isEmpty(), "the students table still exists and has rows");
    }

    private static void statusPersists() throws Exception {
        ServiceRequest saved = service().submitRequest("ZT-3", "ZT Status", "DOCUMENT", 2, "ZT transcript");
        service().updateStatus(saved.getTicketNumber(), RequestStatus.IN_PROGRESS);
        check(service().findByTicket(saved.getTicketNumber()).getStatus() == RequestStatus.IN_PROGRESS, "IN_PROGRESS stored");
        service().updateStatus(saved.getTicketNumber(), RequestStatus.COMPLETED);
        check(service().findByTicket(saved.getTicketNumber()).getStatus() == RequestStatus.COMPLETED, "COMPLETED stored");
        try {
            service().updateStatus(saved.getTicketNumber(), RequestStatus.PENDING);
            check(false, "going backwards should be rejected");
        } catch (RuleViolationException expected) {
            check(true, "going backwards rejected");
        }
    }

    private static void processNextPersists() throws Exception {
        RequestService service = service();
        service.submitRequest("ZT-4", "ZT Low", "ENROLLMENT", 1, "ZT low priority");
        ServiceRequest urgent = service.submitRequest("ZT-5", "ZT Urgent", "ADVISING", 5, "ZT urgent advice");
        // Process Next looks at ALL pending requests. If one of YOUR real requests would be picked, do not touch it.
        ServiceRequest top = service.list(RequestStatus.PENDING, null, campusconnect.service.RequestSort.PRIORITY_HIGH_FIRST).get(0);
        if (top.getRequestId() != urgent.getRequestId()) {
            throw new Skipped("another pending request (" + top.getTicketNumber() + ") would be picked first, "
                    + "so this test leaves it alone. Run it on an empty database to include it.");
        }
        ProcessResult result = service.processNext();
        check(result.isProcessed() && result.getRequest().getRequestId() == urgent.getRequestId(), "the priority-5 request was picked");
        check(service().findByTicket(urgent.getTicketNumber()).getStatus() == RequestStatus.IN_PROGRESS, "IN_PROGRESS stored after reload");
    }

    private static void deleteAndNoReuse() throws Exception {
        ServiceRequest first = service().submitRequest("ZT-6", "ZT Delete", "ENROLLMENT", 2, "ZT to delete");
        service().deleteRequest(first.getTicketNumber());
        try {
            service().findByTicket(first.getTicketNumber());
            check(false, "the deleted ticket should not be found");
        } catch (campusconnect.exception.NotFoundException expected) {
            check(true, "deleted ticket not found");
        }
        ServiceRequest second = service().submitRequest("ZT-6", "ZT Delete", "ENROLLMENT", 2, "ZT after delete");
        check(second.getRequestId() > first.getRequestId(), "new ticket number " + second.getTicketNumber()
                + " is higher than the deleted " + first.getTicketNumber());
    }

    private static void rollbackStoresNothing() throws Exception {
        JdbcRequestRepository repository = new JdbcRequestRepository(config);
        try {
            repository.inTransaction(() -> {
                repository.saveStudent(new campusconnect.model.Student("ZT-7", "ZT Rolled Back"));
                throw new RuleViolationException("simulated failure after the first write");
            });
            check(false, "the transaction should have thrown");
        } catch (RuleViolationException expected) {
            check(!new JdbcRequestRepository(config).findStudent("ZT-7").isPresent(), "the student written before the failure is NOT stored");
        }
    }

    private static void nameMismatchRejected() throws Exception {
        service().submitRequest("ZT-8", "ZT Original Name", "DOCUMENT", 2, "ZT first");
        try {
            service().submitRequest("ZT-8", "ZT Someone Else", "DOCUMENT", 2, "ZT second");
            check(false, "a different name for the same ID should be rejected");
        } catch (RuleViolationException expected) {
            check(true, "rejected: " + expected.getMessage());
        }
        check(service().search("ZT second").isEmpty(), "the rejected request was not stored");
    }

    private static void tooLongRejected() throws Exception {
        try {
            service().submitRequest("ZT-9", "ZT Long", "PAYMENT", 3, "D".repeat(501));
            check(false, "a 501-character description should be rejected");
        } catch (ValidationException expected) {
            check(expected.getMessage().contains("too long"), "501-character description rejected: " + expected.getMessage());
        }
        try {
            service().submitRequest("ZT-9", "N".repeat(101), "PAYMENT", 3, "ZT ok");
            check(false, "a 101-character name should be rejected");
        } catch (ValidationException expected) {
            check(true, "101-character name rejected");
        }
        check(service().listStudents().stream().noneMatch(s -> s.getStudentId().equals("ZT-9")), "nothing was stored for ZT-9");
    }

    /** Talks to the database directly, to prove the CHECK rules in schema.sql are really installed. */
    private static void checkRulesExist() throws Exception {
        try (Connection c = config.open()) {
            exec(c, "INSERT INTO students (student_id, full_name) VALUES ('ZT-10', 'ZT check')");
            exec(c, "INSERT INTO service_requests (student_id, category, priority, description, status) "
                    + "VALUES ('ZT-10', 'ENROLLMENT', 9, 'ZT bad priority', 'PENDING')");
            check(false, "priority 9 should be refused by the database (import the corrected schema.sql)");
        } catch (SQLException expected) {
            check(true, "database refused priority 9");
        }
        try (Connection c = config.open()) {
            exec(c, "INSERT INTO service_requests (student_id, category, priority, description, status) "
                    + "VALUES ('ZT-10', 'LAUNDRY', 3, 'ZT bad category', 'PENDING')");
            check(false, "category LAUNDRY should be refused by the database (import the corrected schema.sql)");
        } catch (SQLException expected) {
            check(true, "database refused category LAUNDRY");
        }
    }

    private static void unreachableServer() throws Exception {
        Path file = Files.createTempFile("dbtest", ".properties");
        String previous = System.getProperty("db.config");
        try {
            Files.write(file, ("db.host=localhost\ndb.port=3999\ndb.user=nobody\ndb.password=nothing\ndb.name="
                    + config.databaseName() + "\n").getBytes());
            System.setProperty("db.config", file.toString());
            DbConfig wrong = DbConfig.load();
            long start = System.currentTimeMillis();
            try {
                new RequestService(new JdbcRequestRepository(wrong)).search("");
                check(false, "a StorageException was expected");
            } catch (StorageException expected) {
                check(expected.getMessage().contains("cannot be reached"), "friendly message: " + expected.getMessage());
            }
            check(System.currentTimeMillis() - start < 10000, "failed within 10 seconds");
        } finally {
            if (previous == null) System.clearProperty("db.config"); else System.setProperty("db.config", previous);
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // a temporary file is left behind; harmless
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private static RequestService service() {
        return new RequestService(new JdbcRequestRepository(config));
    }

    private static void exec(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    /** Removes every ZT- record, requests first. */
    private static void cleanup() throws SQLException {
        try (Connection c = config.open()) {
            exec(c, "DELETE FROM service_requests WHERE student_id LIKE 'ZT-%'");
            exec(c, "DELETE FROM students WHERE student_id LIKE 'ZT-%'");
        }
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }

    private static void run(String name, Body body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Skipped why) {
            skipped++;
            System.out.println("SKIP: " + name + "  ->  " + why.getMessage());
        } catch (Throwable problem) {
            failed++;
            System.out.println("FAIL: " + name + "  ->  " + problem);
        }
    }
}
