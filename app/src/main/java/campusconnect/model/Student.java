package campusconnect.model;

import campusconnect.exception.ValidationException;

/** A student who submits CampusConnect service requests. */
public final class Student {
    private final String studentId;
    private final String name;

    public Student(String studentId, String name) throws ValidationException {
        this.studentId = Validator.requireText(studentId, "Student ID");
        this.name = Validator.requireText(name, "Student name");
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name + " (" + studentId + ")";
    }
}
