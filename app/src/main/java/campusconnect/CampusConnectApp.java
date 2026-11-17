package campusconnect;

import campusconnect.exception.StorageException;
import campusconnect.repository.DbConfig;
import campusconnect.repository.InMemoryRequestRepository;
import campusconnect.repository.JdbcRequestRepository;
import campusconnect.repository.RequestRepository;
import campusconnect.service.RequestService;
import campusconnect.ui.MainFrame;
import campusconnect.ui.Theme;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Starts the CampusConnect Swing application.
 * It connects to the MariaDB database named in db.properties. If the database cannot be reached, a message
 * explains why and the user chooses: fix it and start again, or try the screens with TEMPORARY memory
 * (nothing is saved in that mode, and the window title says so).
 */
public final class CampusConnectApp {
    private CampusConnectApp() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.loadSavedMode();
            Theme.install();
            String where;
            RequestRepository repository;
            try {
                DbConfig config = DbConfig.load();
                JdbcRequestRepository jdbc = new JdbcRequestRepository(config);
                jdbc.checkConnection();
                repository = jdbc;
                where = "Database: " + config.databaseName();
            } catch (StorageException problem) {
                Object[] choices = {"Use temporary memory (not saved)", "Exit"};
                int choice = JOptionPane.showOptionDialog(null,
                        problem.getMessage() + "\n\nYou can fix this and start CampusConnect again, or try the screens "
                                + "with temporary memory. Nothing is saved in that mode.",
                        "CampusConnect cannot reach the database", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.WARNING_MESSAGE, null, choices, choices[1]);
                if (choice != 0) return;
                repository = new InMemoryRequestRepository();
                where = "TEMPORARY memory - nothing is saved";
            }
            MainFrame frame = new MainFrame(new RequestService(repository));
            frame.setTitle(frame.getTitle() + "  [" + where + "]");
            frame.setVisible(true);
        });
    }
}
