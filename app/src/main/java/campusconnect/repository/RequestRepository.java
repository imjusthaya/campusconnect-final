package campusconnect.repository;

import campusconnect.model.ServiceRequest;
import campusconnect.model.Student;
import java.util.List;
import java.util.Optional;

/**
 * Storage contract for CampusConnect. The service layer only talks to this interface.
 * Today it is implemented in memory; later a JDBC class will implement the same methods
 * and the service rules will not change.
 *
 * After changing an object (for example moving a request to a new status), the service
 * must call saveRequest again so a database version can store the change.
 */
public interface RequestRepository {

    void saveStudent(Student student);
    Optional<Student> findStudent(String studentId);
    List<Student> findAllStudents();

    /** Stores the request. A new request (ID 0) receives its ID here, which never repeats. Returns the same request. */
    ServiceRequest saveRequest(ServiceRequest request);
    Optional<ServiceRequest> findRequest(long requestId);

    /** All requests, oldest first (by request ID). */
    List<ServiceRequest> findAllRequests();

    /** Removes the request. Returns true if it existed. */
    boolean deleteRequest(long requestId);
}
