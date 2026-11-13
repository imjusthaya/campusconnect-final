package campusconnect;

import campusconnect.repository.InMemoryRequestRepository;
import campusconnect.service.RequestService;
import campusconnect.ui.MainFrame;
import campusconnect.ui.Theme;
import javax.swing.SwingUtilities;

/**
 * Starts the CampusConnect Swing application.
 * Storage is in memory for now; a JDBC repository will replace it without changing the screens.
 */
public final class CampusConnectApp {
    private CampusConnectApp() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainFrame(new RequestService(new InMemoryRequestRepository())).setVisible(true);
        });
    }
}
