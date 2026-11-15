package campusconnect.repository;

import campusconnect.exception.RequestException;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.model.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stores students and service requests in MariaDB through JDBC. It implements the same RequestRepository
 * contract as the in-memory version, so the service rules and the screens do not change.
 *
 * Safety rules used in every method:
 *  - every value goes in through a PreparedStatement "?" (never joined into the SQL text);
 *  - every Connection, Statement and ResultSet is closed by try-with-resources;
 *  - every INSERT/UPDATE/DELETE checks how many rows it affected;
 *  - objects are rebuilt through the normal model constructors, so stored data is validated again.
 *
 * Without a transaction each call opens its own short connection, so the program recovers by itself
 * after MySQL was stopped and started again. Inside inTransaction(...) all calls on the same thread share
 * one connection, and everything is committed or rolled back together.
 */
public final class JdbcRequestRepository implements RequestRepository {

    private static final String REQUEST_SELECT =
            "SELECT r.request_id, r.student_id, r.category, r.priority, r.description, r.status, s.full_name "
            + "FROM service_requests r JOIN students s ON s.student_id = r.student_id ";

    /** One piece of JDBC work that returns a value. */
    @FunctionalInterface
    private interface SqlWork<T> {
        T run(Connection connection) throws SQLException;
    }

    private final DbConfig config;
    private final ThreadLocal<Connection> transaction = new ThreadLocal<>();

    public JdbcRequestRepository(DbConfig config) {
        if (config == null) throw new IllegalArgumentException("Database settings are required.");
        this.config = config;
    }

    /**
     * Opens one connection and reads the tables once, so a wrong password, a stopped MySQL or a missing
     * schema is found at start-up. Throws a StorageException that says what to fix.
     */
    public void checkConnection() {
        withConnection(c -> {
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM students")) {
                rs.next();
                return null;
            }
        });
        withConnection(c -> {
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM service_requests")) {
                rs.next();
                return null;
            }
        });
    }

    // ------------------------------------------------------------------ transactions

    @Override
    public <T> T inTransaction(Work<T> work) throws RequestException {
        if (transaction.get() != null) {
            return work.run();              // already inside a transaction: join it
        }
        Connection connection;
        try {
            connection = config.open();
            connection.setAutoCommit(false);
        } catch (SQLException problem) {
            throw config.problem(problem);
        }
        transaction.set(connection);
        boolean committed = false;
        try {
            T result = work.run();
            connection.commit();
            committed = true;
            return result;
        } catch (SQLException problem) {    // only commit() can throw this here
            throw config.problem(problem);
        } finally {
            transaction.remove();
            if (!committed) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                    // the connection is probably gone; the server rolls back by itself
                }
            }
            try {
                connection.close();
            } catch (SQLException ignored) {
                // nothing more to do
            }
        }
    }

    private <T> T withConnection(SqlWork<T> work) {
        Connection shared = transaction.get();
        try {
            if (shared != null) {
                return work.run(shared);    // the transaction owns (and later closes) this connection
            }
            try (Connection connection = config.open()) {
                return work.run(connection);
            }
        } catch (SQLException problem) {
            throw config.problem(problem);
        }
    }

    // ------------------------------------------------------------------ students

    @Override
    public void saveStudent(Student student) {
        withConnection(c -> {
            try (PreparedStatement update = c.prepareStatement(
                    "UPDATE students SET full_name = ? WHERE student_id = ?")) {
                update.setString(1, student.getName());
                update.setString(2, student.getStudentId());
                if (update.executeUpdate() == 1) return null;
            }
            try (PreparedStatement insert = c.prepareStatement(
                    "INSERT INTO students (student_id, full_name) VALUES (?, ?)")) {
                insert.setString(1, student.getStudentId());
                insert.setString(2, student.getName());
                requireOneRow(insert.executeUpdate(), "save student " + student.getStudentId());
            }
            return null;
        });
    }

    @Override
    public Optional<Student> findStudent(String studentId) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT student_id, full_name FROM students WHERE student_id = ?")) {
                ps.setString(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(student(rs, "student_id", "full_name")) : Optional.<Student>empty();
                }
            }
        });
    }

    @Override
    public List<Student> findAllStudents() {
        return withConnection(c -> {
            List<Student> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT student_id, full_name FROM students ORDER BY student_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(student(rs, "student_id", "full_name"));
            }
            return list;
        });
    }

    // ------------------------------------------------------------------ requests

    @Override
    public ServiceRequest saveRequest(ServiceRequest request) {
        return withConnection(c -> {
            if (request.getRequestId() == 0) {
                try (PreparedStatement insert = c.prepareStatement(
                        "INSERT INTO service_requests (student_id, category, priority, description, status) "
                                + "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    insert.setString(1, request.getStudent().getStudentId());
                    insert.setString(2, request.getCategory().name());
                    insert.setInt(3, request.getPriority());
                    insert.setString(4, request.getDescription());
                    insert.setString(5, request.getStatus().name());
                    requireOneRow(insert.executeUpdate(), "insert request");
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("The database did not return the new request ID.");
                        request.assignId(keys.getLong(1));
                    }
                }
            } else {
                // Only the status can change after a request is created.
                try (PreparedStatement update = c.prepareStatement(
                        "UPDATE service_requests SET status = ? WHERE request_id = ?")) {
                    update.setString(1, request.getStatus().name());
                    update.setLong(2, request.getRequestId());
                    requireOneRow(update.executeUpdate(), "update request " + request.getTicketNumber());
                }
            }
            return request;
        });
    }

    @Override
    public Optional<ServiceRequest> findRequest(long requestId) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(REQUEST_SELECT + "WHERE r.request_id = ?")) {
                ps.setLong(1, requestId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(request(rs)) : Optional.<ServiceRequest>empty();
                }
            }
        });
    }

    @Override
    public List<ServiceRequest> findAllRequests() {
        return withConnection(c -> {
            List<ServiceRequest> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(REQUEST_SELECT + "ORDER BY r.request_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(request(rs));
            }
            return list;
        });
    }

    @Override
    public boolean deleteRequest(long requestId) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM service_requests WHERE request_id = ?")) {
                ps.setLong(1, requestId);
                return ps.executeUpdate() == 1;
            }
        });
    }

    // ------------------------------------------------------------------ row -> object

    private static Student student(ResultSet rs, String idColumn, String nameColumn) throws SQLException {
        try {
            return new Student(rs.getString(idColumn), rs.getString(nameColumn));
        } catch (RequestException problem) {
            throw invalidRow("student", problem);
        }
    }

    /** Rebuilds a request. The status is replayed step by step, because only PENDING -> IN_PROGRESS -> COMPLETED is allowed. */
    private static ServiceRequest request(ResultSet rs) throws SQLException {
        try {
            Student student = student(rs, "student_id", "full_name");
            ServiceRequest request = ServiceRequest.create(student, rs.getString("category"),
                    rs.getInt("priority"), rs.getString("description"));
            request.assignId(rs.getLong("request_id"));
            RequestStatus status = RequestStatus.valueOf(rs.getString("status"));
            if (status == RequestStatus.IN_PROGRESS || status == RequestStatus.COMPLETED) {
                request.moveTo(RequestStatus.IN_PROGRESS);
            }
            if (status == RequestStatus.COMPLETED) {
                request.moveTo(RequestStatus.COMPLETED);
            }
            return request;
        } catch (RequestException | IllegalArgumentException problem) {
            throw invalidRow("request", problem);
        }
    }

    // ------------------------------------------------------------------ small helpers

    private static void requireOneRow(int rows, String action) throws SQLException {
        if (rows != 1) {
            throw new SQLException("Expected to change exactly 1 row when trying to " + action + " but changed " + rows + ".");
        }
    }

    private static SQLException invalidRow(String what, Exception cause) {
        return new SQLException("A stored " + what + " record is not valid: " + cause.getMessage(), cause);
    }
}
