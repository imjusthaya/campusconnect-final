package campusconnect.ui;

import campusconnect.model.RequestCategory;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.service.RequestSummary;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTable;

/** Summary screen: counts, average estimate and the highest-priority request, with two small charts. */
final class SummaryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final RowTableModel model = new RowTableModel("Measure", "Value");
    private final JTable table = new JTable(model);
    private final BarChart categoryChart = new BarChart();
    private final BarChart statusChart = new BarChart();

    SummaryPanel(UiContext ctx) {
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        add(Ui.pageTitle("Summary", "Counts, the average estimate and the highest-priority request."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildChartCard(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildTableCard() {
        ModernButton refreshButton = new ModernButton("Refresh Summary", ModernButton.Kind.PRIMARY);
        refreshButton.addActionListener(e -> reload());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE));
        toolbar.add(refreshButton);

        Card card = new Card(new BorderLayout());
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scrollTable(table, 460, 260), BorderLayout.CENTER);
        return card;
    }

    /** Lets a chart use the full card width and as many rows as it has. */
    private static BarChart roomFor(BarChart chart) {
        chart.setAlignmentX(LEFT_ALIGNMENT);
        chart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        return chart;
    }

    private JPanel buildChartCard() {
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        stack.add(RequestsPanel.stretch(Ui.sectionTitle("Requests by category")));
        stack.add(Box.createVerticalStrut(10));
        stack.add(roomFor(categoryChart));
        stack.add(Box.createVerticalStrut(22));
        stack.add(RequestsPanel.stretch(Ui.sectionTitle("Requests by status")));
        stack.add(Box.createVerticalStrut(10));
        stack.add(roomFor(statusChart));
        stack.add(Box.createVerticalGlue());

        Card card = new Card(new BorderLayout());
        card.setPreferredSize(new Dimension(380, 100));
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    void reload() {
        ctx.run(() -> ctx.service().getSummary(), (RequestSummary s) -> {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[] {"Total requests", String.valueOf(s.getTotalRequests())});
            Map<String, Integer> byCategory = new LinkedHashMap<>();
            for (Map.Entry<RequestCategory, Integer> e : s.getCategoryCounts().entrySet()) {
                rows.add(new Object[] {"Category - " + pretty(e.getKey().name()), String.valueOf(e.getValue())});
                byCategory.put(e.getKey().name(), e.getValue());
            }
            Map<String, Integer> byStatus = new LinkedHashMap<>();
            for (Map.Entry<RequestStatus, Integer> e : s.getStatusCounts().entrySet()) {
                rows.add(new Object[] {"Status - " + pretty(e.getKey().name()), String.valueOf(e.getValue())});
                byStatus.put(e.getKey().name().replace('_', ' '), e.getValue());
            }
            rows.add(new Object[] {"Average estimated days", String.format("%.2f", s.getAverageEstimatedDays())});
            ServiceRequest top = s.getHighestPriorityRequest();
            rows.add(new Object[] {"Highest-priority request (first entered if tied)",
                    top == null ? "none" : top.getTicketNumber() + " - " + top.getStudent().getName()
                            + " (priority " + top.getPriority() + ")"});
            model.setRows(rows);
            categoryChart.setValues(byCategory);
            statusChart.setValues(byStatus);
            ctx.setStatus("Summary updated.");
        });
    }

    private static String pretty(String raw) {
        return raw.charAt(0) + raw.substring(1).toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }
}
