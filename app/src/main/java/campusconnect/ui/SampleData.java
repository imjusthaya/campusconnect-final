package campusconnect.ui;

import campusconnect.exception.RequestException;
import campusconnect.service.RequestService;

/** A few requests so testers can try the screens quickly. Only loads into an EMPTY system. */
final class SampleData {
    private SampleData() { }

    /** Returns a short message saying what happened. */
    static String load(RequestService service) throws RequestException {
        if (!service.search("").isEmpty()) {
            return "Sample data was NOT loaded: it can only be added when there are no requests yet.";
        }
        service.submitRequest("202511656", "Maxine Leslie Robinos", "ENROLLMENT", 1, "entrance scholarship");
        service.submitRequest("202509578", "Daniel B. Buenaseda", "PAYMENT", 1, "downpayment");
        service.submitRequest("202567665", "Justine Dhale T. Malalad", "ADVISING", 5, "program advice");
        service.submitRequest("202508785", "Justine Gilbert O. Obosa", "DOCUMENT", 2, "transcript of grades");
        service.submitRequest("202511567", "Andrew Jarala", "ENROLLMENT", 1, "course adjustment");
        return "Sample data loaded: 5 requests. Tip: click \"Process Next\" and see that the priority-5 "
                + "advising request goes first.";
    }
}
