package campusconnect_tsa2;

/** Common state and behavior shared by all CampusConnect service requests. */
public abstract class ServiceRequest implements Prioritizable {
    public static final int MIN_PRIORITY = 1;
    public static final int MAX_PRIORITY = 5;

    private static int nextTicketNumber = 1;

    private final String ticketNumber;
    private final Student student;
    private final String category;
    private final int priority;
    private final String description;

    protected ServiceRequest(Student student, String category, int priority, String description) {
        if (student == null) {
            throw new IllegalArgumentException("Student is required.");
        }
        this.student = student;
        this.category = requireText(category, "Category").toUpperCase();
        if (!isValidCategory(this.category)) {
            throw new IllegalArgumentException("Invalid service category: " + this.category);
        }
        if (priority < MIN_PRIORITY || priority > MAX_PRIORITY) {
            throw new IllegalArgumentException("Priority must be between "
                    + MIN_PRIORITY + " and " + MAX_PRIORITY + ".");
        }
        this.priority = priority;
        this.description = requireText(description, "Description");
        this.ticketNumber = generateTicketNumber();
    }

    private static String generateTicketNumber() {
        synchronized (ServiceRequest.class) {
            return String.format("CC-%04d", nextTicketNumber++);
        }
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    private static boolean isValidCategory(String category) {
        return category.equals("ENROLLMENT") || category.equals("DOCUMENT")
                || category.equals("PAYMENT") || category.equals("ADVISING");
    }

    /** Each concrete request type supplies its own base estimate. */
    public abstract int estimateDays();

    /** Applies the verified TSA1 priority adjustment without allowing zero days. */
    protected final int applyPriorityAdjustment(int baseDays) {
        if (baseDays < 1) {
            throw new IllegalArgumentException("Base estimate must be at least one working day.");
        }
        if (isHighPriority() && baseDays > 1) {
            return baseDays - 1;
        }
        return baseDays;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public Student getStudent() {
        return student;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public boolean isHighPriority() {
        return priority == MAX_PRIORITY;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "ServiceRequest{" + "ticketNumber='" + ticketNumber + '\''
                + ", student=" + student + ", category='" + category + '\''
                + ", priority=" + priority + ", description='" + description + '\''
                + ", estimatedDays=" + estimateDays() + '}';
    }
}
