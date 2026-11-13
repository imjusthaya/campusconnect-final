package campusconnect.ui;

/** The screens of the application. The sidebar, the dashboard cards and the quick actions all use this. */
public enum Page {
    DASHBOARD("Dashboard"),
    REQUESTS("Requests"),
    NEW_REQUEST("New Request"),
    SUMMARY("Summary");

    private final String label;

    Page(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
