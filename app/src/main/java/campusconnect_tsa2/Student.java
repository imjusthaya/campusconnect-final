package campusconnect_tsa2;

/** Represents a student who submits CampusConnect service requests. */
public final class Student {
    private final String studentId;
    private final String name;

    public Student(String studentId, String name) {
        this.studentId = requireText(studentId, "Student ID");
        this.name = requireText(name, "Student name");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + studentId + ")";
    }
}
