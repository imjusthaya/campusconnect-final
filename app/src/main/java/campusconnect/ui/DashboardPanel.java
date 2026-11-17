package campusconnect.ui;

import campusconnect.model.RequestCategory;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.service.RequestSort;
import campusconnect.service.RequestSummary;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Home screen: four key numbers at a glance, a few more facts, a small chart and quick actions. */
final class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Everything the dashboard shows, gathered on the worker thread. */
    private record Snapshot(RequestSummary summary, List<ServiceRequest> pending, int students) { }

    private final transient UiContext ctx;
    private final StatCard pendingCard = new StatCard("Pending", Theme.GOLD, Theme.INK_ON_GOLD);
    private final StatCard progressCard = new StatCard("In Progress", Theme.GREEN, Color.WHITE);
    private final StatCard completedCard = new StatCard("Completed", Theme.DEEP_GREEN, Color.WHITE);
    private final StatCard urgentCard = new StatCard("Urgent Pending", Theme.RED, Color.WHITE);
    private final JLabel totalValue = valueLabel();
    private final JLabel averageValue = valueLabel();
    private final JLabel nextValue = valueLabel();
    private final JLabel studentsValue = valueLabel();
    private final BarChart chart = new BarChart();
    private final JComponent emptyHint = Ui.hint(
            "There are no requests yet. Choose Load sample data to try the screens.", 280);

    DashboardPanel(UiContext ctx) {
        super(new BorderLayout(0, 20));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        add(Ui.pageTitle("Dashboard", "Student service requests at a glance."), BorderLayout.NORTH);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 4, 24, 0));
        cards.setOpaque(false);
        pendingCard.addActionListener(e -> ctx.showPage(Page.REQUESTS));
        progressCard.addActionListener(e -> ctx.showPage(Page.REQUESTS));
        completedCard.addActionListener(e -> ctx.showPage(Page.REQUESTS));
        urgentCard.addActionListener(e -> ctx.showPage(Page.REQUESTS));
        cards.add(pendingCard);
        cards.add(progressCard);
        cards.add(completedCard);
        cards.add(urgentCard);
        cards.setAlignmentX(LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        stack.add(cards);
        stack.add(Box.createVerticalStrut(24));

        JPanel lower = new JPanel(new GridLayout(1, 3, 24, 0));
        lower.setOpaque(false);
        lower.add(quickActionsCard());
        lower.add(glanceCard());
        lower.add(chartCard());
        lower.setAlignmentX(LEFT_ALIGNMENT);
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        stack.add(lower);
        stack.add(Box.createVerticalGlue());
        add(stack, BorderLayout.CENTER);
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(Theme.font(Font.BOLD, 15));
        label.setForeground(Theme.INK);
        return label;
    }

    private JPanel quickActionsCard() {
        Card card = new Card(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(Ui.sectionTitle("Quick actions"), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 10));
        buttons.setOpaque(false);
        ModernButton submit = new ModernButton("New request", ModernButton.Kind.PRIMARY);
        ModernButton process = new ModernButton("Process next request", ModernButton.Kind.ACCENT);
        ModernButton view = new ModernButton("View all requests", ModernButton.Kind.GHOST);
        ModernButton sample = new ModernButton("Load sample data", ModernButton.Kind.GHOST);
        submit.addActionListener(e -> ctx.showPage(Page.NEW_REQUEST));
        process.addActionListener(e -> ctx.processNext());
        view.addActionListener(e -> ctx.showPage(Page.REQUESTS));
        sample.addActionListener(e -> ctx.loadSampleData());
        buttons.add(submit);
        buttons.add(process);
        buttons.add(view);
        buttons.add(sample);
        card.add(buttons, BorderLayout.CENTER);
        emptyHint.setVisible(false);
        card.add(emptyHint, BorderLayout.SOUTH);
        return card;
    }

    private JPanel glanceCard() {
        Card card = new Card(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(Ui.sectionTitle("Requests at a glance"), BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridBagLayout());
        rows.setOpaque(false);
        addRow(rows, 0, "Total requests", totalValue);
        addRow(rows, 1, "Average estimate (days)", averageValue);
        addRow(rows, 2, "Next in line", nextValue);
        addRow(rows, 3, "Students", studentsValue);
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private static void addRow(JPanel rows, int index, String caption, JLabel value) {
        JLabel label = new JLabel(caption);
        label.setFont(Theme.font(Font.PLAIN, 14));
        label.setForeground(Theme.MUTED);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = index;
        left.weightx = 1;
        left.weighty = 1;
        left.anchor = GridBagConstraints.WEST;
        rows.add(label, left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = index;
        right.anchor = GridBagConstraints.EAST;
        rows.add(value, right);
    }

    private JPanel chartCard() {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(Ui.sectionTitle("Requests by category"), BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    /** Fills the cards and the chart from the current requests. */
    void reload() {
        ctx.run(() -> new Snapshot(ctx.service().getSummary(),
                ctx.service().list(RequestStatus.PENDING, null, RequestSort.PRIORITY_HIGH_FIRST),
                ctx.service().listStudents().size()), snapshot -> {
            RequestSummary summary = snapshot.summary();
            pendingCard.setValue(summary.getStatusCounts().getOrDefault(RequestStatus.PENDING, 0));
            progressCard.setValue(summary.getStatusCounts().getOrDefault(RequestStatus.IN_PROGRESS, 0));
            completedCard.setValue(summary.getStatusCounts().getOrDefault(RequestStatus.COMPLETED, 0));
            int urgent = 0;
            for (ServiceRequest r : snapshot.pending()) {
                if (r.isHighPriority()) urgent++;
            }
            urgentCard.setValue(urgent);

            totalValue.setText(String.valueOf(summary.getTotalRequests()));
            averageValue.setText(String.format("%.2f", summary.getAverageEstimatedDays()));
            nextValue.setText(snapshot.pending().isEmpty() ? "none waiting"
                    : snapshot.pending().get(0).getTicketNumber());
            studentsValue.setText(String.valueOf(snapshot.students()));

            Map<String, Integer> byCategory = new LinkedHashMap<>();
            for (RequestCategory category : RequestCategory.values()) {
                byCategory.put(category.name(), summary.getCategoryCounts().getOrDefault(category, 0));
            }
            chart.setValues(byCategory);
            emptyHint.setVisible(summary.getTotalRequests() == 0);
        });
    }
}
