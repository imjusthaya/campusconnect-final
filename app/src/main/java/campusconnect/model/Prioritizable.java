package campusconnect.model;

/** Describes requests that expose a comparable priority level. */
public interface Prioritizable {
    int getPriority();

    /** Returns true when the request has the maximum supported priority. */
    boolean isHighPriority();
}
