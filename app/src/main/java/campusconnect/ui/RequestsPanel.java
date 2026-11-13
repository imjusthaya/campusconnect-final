package campusconnect.ui;

import campusconnect.model.RequestCategory;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.service.RequestSort;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Requests screen: search, filter and sort the list on the left; the selected request and its
 * actions (Process Next, change status, delete) on the right. Which status changes are allowed
 * is decided by the service, not by this screen.
 */
final class RequestsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String ANY = "Any";
    private static final String NOTHING_SELECTED = "No request selected";

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("Ticket", "Student", "Category", "Priority",
            "Est. days", "Status", "Description");
    private final JTable table = new JTable(model);

    private final JTextField searchField = Ui.style(new JTextField(22));
    private final JComboBox<Object> statusFilter = Ui.style(new JComboBox<>(withAny(RequestStatus.values())));
    private final JComboBox<Object> categoryFilter = Ui.style(new JComboBox<>(withAny(RequestCategory.values())));
    private final JComboBox<RequestSort> sortBox = Ui.style(new JComboBox<>(RequestSort.values()));

    private final JLabel ticketLabel = new JLabel(NOTHING_SELECTED);
    private final JLabel studentLabel = new JLabel(" ");
    private final JLabel metaLabel = new JLabel(" ");
    private final JTextArea descriptionArea = new JTextArea(4, 22);

    /** True while the Refresh button resets the filters, so the drop-downs do not each reload the list. */
    private boolean resetting;

    RequestsPanel(UiContext ctx) {
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        statusFilter.setRenderer(Ui.prettyEnums());
        categoryFilter.setRenderer(Ui.prettyEnums());
        sortBox.setRenderer(Ui.prettyEnums());
        add(Ui.pageTitle("Requests", "Search, filter and sort requests, then act on the selected one."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildActionCard(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
        onSelectionChanged();
    }

    /** "Any" followed by every value of the enum. */
    private static Object[] withAny(Enum<?>[] values) {
        Object[] items = new Object[values.length + 1];
        items[0] = ANY;
        System.arraycopy(values, 0, items, 1, values.length);
        return items;
    }

    private JPanel buildTableCard() {
        ModernButton searchButton = new ModernButton("Search", ModernButton.Kind.PRIMARY);
        ModernButton refreshButton = new ModernButton("Refresh", ModernButton.Kind.GHOST);
        searchButton.addActionListener(e -> reload());
        searchField.addActionListener(e -> reload());
        statusFilter.addActionListener(e -> reloadUnlessResetting());
        categoryFilter.addActionListener(e -> reloadUnlessResetting());
        sortBox.addActionListener(e -> reloadUnlessResetting());
        refreshButton.addActionListener(e -> {
            resetting = true;
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            categoryFilter.setSelectedIndex(0);
            sortBox.setSelectedIndex(0);
            resetting = false;
            reload();
        });
        searchField.setPreferredSize(new Dimension(280, 38));

        JPanel first = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        first.setOpaque(false);
        first.add(Ui.field("Search ticket, student or description", searchField));
        first.add(Ui.field(" ", searchButton));
        first.add(Ui.field(" ", refreshButton));
        JPanel second = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        second.setOpaque(false);
        second.add(Ui.field("Status", statusFilter));
        second.add(Ui.field("Category", categoryFilter));
        second.add(Ui.field("Sort by", sortBox));

        JPanel toolbar = new JPanel();
        toolbar.setOpaque(false);
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(6, 0, 6, 0)));
        toolbar.add(first);
        toolbar.add(second);

        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(table, 100, 190, 105, 90, 90, 120, 190), BorderLayout.CENTER);
        Ui.pillColumns(table, 5);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectionChanged();
        });
        return card;
    }

    private JPanel buildActionCard() {
        ModernButton processButton = new ModernButton("Process Next", ModernButton.Kind.PRIMARY);
        ModernButton startButton = new ModernButton("Mark In Progress", ModernButton.Kind.ACCENT);
        ModernButton completeButton = new ModernButton("Mark Completed", ModernButton.Kind.GHOST);
        ModernButton deleteButton = new ModernButton("Delete Selected", ModernButton.Kind.DANGER);
        processButton.addActionListener(e -> ctx.processNext());
        startButton.addActionListener(e -> changeStatus(RequestStatus.IN_PROGRESS));
        completeButton.addActionListener(e -> changeStatus(RequestStatus.COMPLETED));
        deleteButton.addActionListener(e -> deleteSelected());

        ticketLabel.setFont(Theme.font(Font.BOLD, 22));
        ticketLabel.setForeground(Theme.INK);
        studentLabel.setFont(Theme.font(Font.PLAIN, 14));
        studentLabel.setForeground(Theme.INK);
        metaLabel.setFont(Theme.font(Font.PLAIN, 13));
        metaLabel.setForeground(Theme.MUTED);
        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);
        descriptionArea.setOpaque(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(Theme.font(Font.PLAIN, 13));
        descriptionArea.setForeground(Theme.MUTED);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder());

        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0));
        pair.setOpaque(false);
        pair.add(startButton);
        pair.add(completeButton);
        JPanel processRow = new JPanel(new GridLayout(1, 1));
        processRow.setOpaque(false);
        processRow.add(processButton);
        JPanel deleteRow = new JPanel(new GridLayout(1, 1));
        deleteRow.setOpaque(false);
        deleteRow.add(deleteButton);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        form.add(stretch(Ui.sectionTitle("Selected request")));
        form.add(Box.createVerticalStrut(14));
        form.add(stretch(ticketLabel));
        form.add(Box.createVerticalStrut(4));
        form.add(stretch(studentLabel));
        form.add(Box.createVerticalStrut(2));
        form.add(stretch(metaLabel));
        form.add(Box.createVerticalStrut(8));
        form.add(stretch(descriptionArea));
        form.add(Box.createVerticalStrut(16));
        form.add(stretch(processRow));
        form.add(Box.createVerticalStrut(10));
        form.add(stretch(pair));
        form.add(Box.createVerticalStrut(10));
        form.add(stretch(deleteRow));
        form.add(Box.createVerticalStrut(16));
        form.add(stretch(Ui.hint("Process Next picks the pending request with the highest priority "
                + "(the earliest one if priorities are equal) and moves it to In progress.", 316)));
        form.add(Box.createVerticalGlue());

        Card card = new Card(new BorderLayout());
        card.setPreferredSize(new Dimension(360, 100));
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    /** Lets a form row use the full width of the card. */
    static <C extends javax.swing.JComponent> C stretch(C component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        return component;
    }

    /** "ENROLLMENT" becomes "Enrollment". */
    private static String pretty(String raw) {
        return raw.isEmpty() ? raw : raw.charAt(0) + raw.substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private void reloadUnlessResetting() {
        if (!resetting) reload();
    }

    void reload() {
        String keyword = searchField.getText();
        Object status = statusFilter.getSelectedItem();
        Object category = categoryFilter.getSelectedItem();
        RequestStatus wantedStatus = status instanceof RequestStatus s ? s : null;
        RequestCategory wantedCategory = category instanceof RequestCategory c ? c : null;
        RequestSort sort = (RequestSort) sortBox.getSelectedItem();
        Object[] selected = Ui.selectedRow(table, model);
        String keepTicket = selected == null ? null : (String) selected[0];
        ctx.run(() -> {
            List<Object[]> rows = new ArrayList<>();
            for (ServiceRequest r : ctx.service().find(keyword, wantedStatus, wantedCategory, sort)) {
                // the last value (student ID) is a hidden key: it is not a table column
                rows.add(new Object[] {r.getTicketNumber(), r.getStudent().getName(),
                        pretty(r.getCategory().name()), r.getPriority(), r.estimateDays(), r.getStatus().name(),
                        r.getDescription(), r.getStudent().getStudentId()});
            }
            return rows;
        }, rows -> {
            model.setRows(rows);
            ctx.setStatus(rows.size() + " request(s) shown.");
            reselect(keepTicket);
            onSelectionChanged();
        });
    }

    /** Puts the selection back on the same ticket after the list is reloaded (if it is still listed). */
    private void reselect(String ticket) {
        if (ticket == null) return;
        for (int i = 0; i < model.getRowCount(); i++) {
            if (ticket.equals(model.rowAt(i)[0])) {
                int view = table.convertRowIndexToView(i);
                table.setRowSelectionInterval(view, view);
                return;
            }
        }
    }

    private void onSelectionChanged() {
        Object[] row = Ui.selectedRow(table, model);
        if (row == null) {
            ticketLabel.setText(NOTHING_SELECTED);
            studentLabel.setText(" ");
            metaLabel.setText("Select a row in the table to see it here.");
            descriptionArea.setText("");
            return;
        }
        ticketLabel.setText((String) row[0]);
        studentLabel.setText(row[1] + " (" + row[7] + ")");
        metaLabel.setText(row[2] + "  ·  priority " + row[3] + "  ·  " + row[4] + " day(s)  ·  "
                + pretty((String) row[5]));
        descriptionArea.setText((String) row[6]);
    }

    private void changeStatus(RequestStatus next) {
        Object[] row = Ui.selectedRow(table, model);
        if (row == null) {
            ctx.setStatus("Select a request in the table first.");
            return;
        }
        String ticket = (String) row[0];
        ctx.run(() -> {
            ctx.service().updateStatus(ticket, next);
            return ticket + " is now " + pretty(next.name()) + ".";
        }, message -> {
            ctx.setStatus(message);
            ctx.refreshAll();
        });
    }

    private void deleteSelected() {
        Object[] row = Ui.selectedRow(table, model);
        if (row == null) {
            ctx.setStatus("Select a request in the table first.");
            return;
        }
        String ticket = (String) row[0];
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete request " + ticket + " (" + row[1] + ", " + row[7] + ")? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        ctx.run(() -> {
            ctx.service().deleteRequest(ticket);
            return ticket + " was deleted.";
        }, message -> {
            ctx.setStatus(message);
            ctx.refreshAll();
        });
    }
}
