package campusconnect.ui;

import campusconnect.exception.RequestException;
import campusconnect.exception.StorageException;
import campusconnect.service.ProcessResult;
import campusconnect.service.RequestService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.WindowConstants;

/**
 * The main CampusConnect window: a sidebar on the left, a top bar, the screens in the middle and a
 * footer. It owns the service and the busy state, and gives every screen the same helper methods
 * (UiContext). It contains no business rules and no SQL.
 */
public final class MainFrame extends JFrame implements UiContext {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(MainFrame.class.getName());

    private final transient RequestService service;
    private final JLabel statusLabel = new JLabel("Ready.");
    private final JPanel busyGlass = new JPanel();
    private final Sidebar sidebar;
    private final JPanel pages = new JPanel(new CardLayout());
    private final DashboardPanel dashboardPanel;
    private final RequestsPanel requestsPanel;
    private final NewRequestPanel newRequestPanel;
    private final SummaryPanel summaryPanel;
    private Page current = Page.DASHBOARD;
    private boolean busy;

    public MainFrame(RequestService service) {
        super("CampusConnect - Student Service Requests");
        this.service = service;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setIconImages(Theme.windowIcons());

        dashboardPanel = new DashboardPanel(this);
        requestsPanel = new RequestsPanel(this);
        newRequestPanel = new NewRequestPanel(this);
        summaryPanel = new SummaryPanel(this);

        pages.setOpaque(false);
        pages.add(dashboardPanel, Page.DASHBOARD.name());
        pages.add(requestsPanel, Page.REQUESTS.name());
        pages.add(newRequestPanel, Page.NEW_REQUEST.name());
        pages.add(summaryPanel, Page.SUMMARY.name());

        sidebar = new Sidebar(this::showPage);
        sidebar.setSelected(Page.DASHBOARD);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(buildTopBar(), BorderLayout.NORTH);
        right.add(pages, BorderLayout.CENTER);
        right.add(buildFooter(), BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        // While busy, a see-through layer swallows mouse clicks so nothing can be clicked twice.
        busyGlass.setOpaque(false);
        busyGlass.addMouseListener(new MouseAdapter() { });
        setGlassPane(busyGlass);

        setMinimumSize(new Dimension(1280, 720));
        setSize(1366, 768);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);   // fill the screen
        pages.setFocusable(true);           // so no button starts with a focus ring
        refreshAll();
        javax.swing.SwingUtilities.invokeLater(pages::requestFocusInWindow);
    }

    // ------------------------------------------------------------------ light / dark mode

    /**
     * Changes the look by opening a new window with the other palette (the service and all its data are kept)
     * and closing this one. The page, the date and the window size are carried over.
     */
    private void switchMode() {
        if (busy) {
            setStatus("Please wait for the current action to finish before changing the look.");
            return;
        }
        Theme.setDark(!Theme.isDark());
        MainFrame next = new MainFrame(service);
        next.setTitle(getTitle());
        next.showPage(current);
        if ((getExtendedState() & MAXIMIZED_BOTH) == 0) {
            next.setExtendedState(NORMAL);
            next.setBounds(getBounds());
        }
        next.setVisible(true);
        dispose();
    }

    // ------------------------------------------------------------------ top bar and footer

    private JPanel buildTopBar() {
        ModernButton hamburger = new ModernButton(Icons.Kind.MENU, "Open or close the menu");
        hamburger.addActionListener(e -> sidebar.toggle());
        ModernButton fileButton = new ModernButton("File", ModernButton.Kind.QUIET);
        ModernButton helpButton = new ModernButton("Help", ModernButton.Kind.QUIET);

        JPopupMenu fileMenu = new JPopupMenu();
        JMenuItem sample = new JMenuItem("Load sample data");
        sample.addActionListener(e -> loadSampleData());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        fileMenu.add(sample);
        fileMenu.addSeparator();
        fileMenu.add(exit);
        fileButton.addActionListener(e -> fileMenu.show(fileButton, 0, fileButton.getHeight()));

        JPopupMenu helpMenu = new JPopupMenu();
        JMenuItem rules = new JMenuItem("Rules in effect");
        rules.addActionListener(e -> JOptionPane.showMessageDialog(this, rulesText(), "Rules in effect",
                JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(rules);
        helpButton.addActionListener(e -> helpMenu.show(helpButton, 0, helpButton.getHeight()));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        left.setOpaque(false);
        left.add(hamburger);
        left.add(fileButton);
        left.add(helpButton);
        ModernButton themeButton = new ModernButton(Theme.isDark() ? "Light mode" : "Dark mode", ModernButton.Kind.QUIET);
        themeButton.setToolTipText("Switch between the light and dark look. Your choice is remembered.");
        themeButton.addActionListener(e -> switchMode());
        left.add(themeButton);

        ModernButton newRequest = new ModernButton("New Request", ModernButton.Kind.ACCENT);
        newRequest.addActionListener(e -> showPage(Page.NEW_REQUEST));
        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        rightSide.setOpaque(false);
        rightSide.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        rightSide.add(newRequest);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        bar.add(left, BorderLayout.WEST);
        bar.add(rightSide, BorderLayout.EAST);
        bar.setPreferredSize(new Dimension(100, 58));
        return bar;
    }

    private JPanel buildFooter() {
        statusLabel.setFont(Theme.font(Font.PLAIN, 13));
        statusLabel.setForeground(Theme.INK);
        JLabel version = new JLabel(Theme.APP_VERSION + "   ·   " + Theme.RIGHTS);
        version.setFont(Theme.font(Font.PLAIN, 12));
        version.setForeground(Theme.MUTED);
        JPanel footer = new JPanel(new BorderLayout(16, 0));
        footer.setBackground(Theme.FOOTER);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(version, BorderLayout.EAST);
        return footer;
    }

    private static String rulesText() {
        return "Categories: ENROLLMENT, DOCUMENT, PAYMENT, ADVISING.   Priority: 1 (lowest) to 5 (highest).\n\n"
                + "Estimated days (from TSA1/TSA2):\n"
                + "  ENROLLMENT 3, DOCUMENT 2, PAYMENT 1, ADVISING 4\n"
                + "  Priority 5 saves one day when the base is more than 1. The estimate is never below 1.\n\n"
                + "Status changes allowed (not yet confirmed by the course):\n"
                + "  PENDING -> IN_PROGRESS -> COMPLETED. No skipping, no going back.\n\n"
                + "Process Next takes the PENDING request with the highest priority (earliest entered if tied)\n"
                + "and moves it to IN_PROGRESS. A deleted ticket number is never used again.\n\n"
                + "Data is saved in the MariaDB database named in the window title. In TEMPORARY memory mode\n"
                + "(shown in the title) nothing is saved and everything is lost when you close the program.";
    }

    // ------------------------------------------------------------------ UiContext

    @Override public RequestService service() { return service; }

    @Override
    public <T> void run(Callable<T> task, Consumer<T> onSuccess) {
        if (busy) {
            setStatus("Please wait: the previous action is still running.");
            return;
        }
        setBusy(true);
        Background.submit(task, result -> {
            setBusy(false);
            onSuccess.accept(result);
        }, problem -> {
            setBusy(false);
            showError(problem);
        });
    }

    @Override
    public void refreshAll() {
        // The screen being shown is reloaded now; the others reload when they are opened.
        reloadCurrentPage();
    }

    @Override
    public void showPage(Page page) {
        if (busy) return;
        current = page;
        ((CardLayout) pages.getLayout()).show(pages, page.name());
        sidebar.setSelected(page);
        reloadCurrentPage();
    }

    @Override
    public void loadSampleData() {
        run(() -> SampleData.load(service), message -> {
            JOptionPane.showMessageDialog(this, message, "Sample data", JOptionPane.INFORMATION_MESSAGE);
            setStatus(message);
            refreshAll();
        });
    }

    @Override
    public void processNext() {
        run(() -> service.processNext(), (ProcessResult result) -> {
            JOptionPane.showMessageDialog(this, result.getMessage(),
                    result.isProcessed() ? "Process Next" : "Nothing to process",
                    result.isProcessed() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            setStatus(result.getMessage());
            refreshAll();
        });
    }

    @Override
    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    @Override
    public void showError(Throwable problem) {
        if (problem instanceof RequestException) {
            JOptionPane.showMessageDialog(this, problem.getMessage(), "Cannot do that", JOptionPane.WARNING_MESSAGE);
            setStatus(problem.getMessage());
        } else if (problem instanceof StorageException) {
            LOG.log(Level.WARNING, "Database problem", problem);
            JOptionPane.showMessageDialog(this, problem.getMessage(), "Database problem", JOptionPane.ERROR_MESSAGE);
            setStatus("Database problem. The data on screen may be out of date; try again.");
        } else {
            LOG.log(Level.SEVERE, "Unexpected error", problem);
            JOptionPane.showMessageDialog(this, "Something went wrong: " + problem,
                    "Unexpected error", JOptionPane.ERROR_MESSAGE);
            setStatus("Unexpected error. See the Output window.");
        }
    }

    // ------------------------------------------------------------------ helpers

    private void reloadCurrentPage() {
        if (busy) return;
        switch (current) {
            case DASHBOARD -> dashboardPanel.reload();
            case REQUESTS -> requestsPanel.reload();
            case NEW_REQUEST -> newRequestPanel.reload();
            default -> summaryPanel.reload();
        }
    }

    private void setBusy(boolean value) {
        busy = value;
        busyGlass.setVisible(value);
        setCursor(value ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        if (value) {
            setStatus("Working...");
        } else if ("Working...".equals(statusLabel.getText())) {
            setStatus("Ready.");   // a screen may replace this with a more useful message right after
        }
    }
}
