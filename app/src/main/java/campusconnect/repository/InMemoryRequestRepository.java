package campusconnect.repository;

import campusconnect.model.ServiceRequest;
import campusconnect.model.Student;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps everything in Maps while the program runs (nothing survives a restart).
 * Maps give fast lookup by ID; LinkedHashMap keeps insertion order, which is also ID order.
 * Request IDs only go up, so a deleted ticket number is never reused.
 * Used for the service-layer tests. The JDBC version replaces it later.
 */
public final class InMemoryRequestRepository implements RequestRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<Long, ServiceRequest> requests = new LinkedHashMap<>();
    private long nextRequestId = 1;

    @Override public void saveStudent(Student student) { students.put(student.getStudentId(), student); }
    @Override public Optional<Student> findStudent(String studentId) { return Optional.ofNullable(students.get(studentId)); }
    @Override public List<Student> findAllStudents() { return new ArrayList<>(students.values()); }

    @Override
    public ServiceRequest saveRequest(ServiceRequest request) {
        if (request.getRequestId() == 0) request.assignId(nextRequestId++);
        requests.put(request.getRequestId(), request);
        return request;
    }

    @Override public Optional<ServiceRequest> findRequest(long requestId) { return Optional.ofNullable(requests.get(requestId)); }
    @Override public List<ServiceRequest> findAllRequests() { return new ArrayList<>(requests.values()); }
    @Override public boolean deleteRequest(long requestId) { return requests.remove(requestId) != null; }
}
