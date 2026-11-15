package campusconnect.model;

import campusconnect.exception.ValidationException;

/** A student who submits CampusConnect service requests. */
public final class Student {
    /** Longest ID and name the database columns can store. */
    public static final int MAX_ID_LENGTH = 20;
    public static final int MAX_NAME_LENGTH = 100;

    private final String studentId;
    private final String name;

    public Student(String studentId, String name) throws ValidationException {
        this.studentId = Validator.requireText(studentId, "Student ID", MAX_ID_LENGTH);
        this.name = Validator.requireText(name, "Student name", MAX_NAME_LENGTH);
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name + " (" + studentId + ")";
    }
}
