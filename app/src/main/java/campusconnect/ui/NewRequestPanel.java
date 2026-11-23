package campusconnect.ui;

import campusconnect.exception.ValidationException;
import campusconnect.model.RequestCategory;
import campusconnect.model.ServiceRequest;
import campusconnect.model.Student;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * New request screen: a form for a student's service request, and a card that shows the
 * estimated time. All checking is done by the service; the estimate shown here comes from the model.
 */
final class NewRequestPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient UiContext ctx;
    private final JTextField idField = Ui.style(new JTextField(14));
    private final JTextField nameField = Ui.style(new JTextField(26));
    private final JComboBox<RequestCategory> categoryBox = Ui.style(new JComboBox<>(RequestCategory.values()));
    private final JSpinner prioritySpinner = Ui.style(new JSpinner(new SpinnerNumberModel(3, 1, 5, 1)));
    private final JTextArea descriptionArea = new JTextArea();
    private final JLabel estimateValue = new JLabel("-");

    NewRequestPanel(UiContext ctx) {
        super(new BorderLayout(0, 18));
        this.ctx = ctx;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        categoryBox.setRenderer(Ui.prettyEnums());
        add(Ui.pageTitle("New Request", "Submit a service request for a student."), BorderLayout.NORTH);

        JPanel cards = new JPanel(new BorderLayout(20, 0));
        cards.setOpaque(false);
        cards.add(buildFormCard(), BorderLayout.CENTER);
        cards.add(buildEstimateCard(), BorderLayout.EAST);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(cards, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        categoryBox.addActionListener(e -> updateEstimate());
        prioritySpinner.addChangeListener(e -> updateEstimate());
        updateEstimate();
    }

    private JPanel buildFormCard() {
        ModernButton submitButton = new ModernButton("Submit Request", ModernButton.Kind.PRIMARY);
        ModernButton clearButton = new ModernButton("Clear Form", ModernButton.Kind.GHOST);
        submitButton.addActionListener(e -> submit());
        clearButton.addActionListener(e -> clearForm());

        JPanel who = new JPanel(new GridLayout(1, 2, 16, 0));
        who.setOpaque(false);
        who.add(Ui.field("Student ID", idField));
        who.add(Ui.field("Student name", nameField));

        prioritySpinner.setToolTipText("1 is the lowest priority, 5 the highest.");
        JPanel what = new JPanel(new GridLayout(1, 2, 16, 0));
        what.setOpaque(false);
        what.add(Ui.field("Category", categoryBox));
        what.add(Ui.field("Priority (1 = lowest, 5 = highest)", prioritySpinner));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(submitButton);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(clearButton);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        form.add(RequestsPanel.stretch(Ui.sectionTitle("Submit a service request")));
        form.add(Box.createVerticalStrut(16));
        form.add(RequestsPanel.stretch(who));
        form.add(Box.createVerticalStrut(14));
        form.add(RequestsPanel.stretch(what));
        form.add(Box.createVerticalStrut(14));
        form.add(RequestsPanel.stretch(Ui.field("Description", Ui.textArea(descriptionArea, 6))));
        form.add(Box.createVerticalStrut(20));
        form.add(RequestsPanel.stretch(buttons));
        form.add(Box.createVerticalGlue());

        Card card = new Card(new BorderLayout());
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEstimateCard() {
        estimateValue.setFont(Theme.font(Font.BOLD, 64));
        estimateValue.setForeground(Theme.GREEN_DARK);
        JLabel caption = new JLabel("working day(s) estimated");
        caption.setFont(Theme.font(Font.PLAIN, 14));
        caption.setForeground(Theme.MUTED);

        JPanel rows = new JPanel(new GridBagLayout());
        rows.setOpaque(false);
        int index = 0;
        for (RequestCategory category : RequestCategory.values()) {
            addRow(rows, index++, pretty(category.name()), baseDays(category) + " day(s)");
        }

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        form.add(RequestsPanel.stretch(Ui.sectionTitle("Estimated time")));
        form.add(Box.createVerticalStrut(8));
        form.add(RequestsPanel.stretch(estimateValue));
        form.add(RequestsPanel.stretch(caption));
        form.add(Box.createVerticalStrut(22));
        form.add(RequestsPanel.stretch(Ui.sectionTitle("Usual time by category")));
        form.add(Box.createVerticalStrut(8));
        form.add(RequestsPanel.stretch(rows));
        form.add(Box.createVerticalStrut(12));
        form.add(RequestsPanel.stretch(Ui.hint("Priority 5 saves one day (never below 1 day). "
                + "The estimate is worked out for you when the request is saved.", 316)));
        form.add(Box.createVerticalGlue());

        Card card = new Card(new BorderLayout());
        card.add(form, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(360, card.getPreferredSize().height));
        return card;
    }

    private static void addRow(JPanel rows, int index, String caption, String value) {
        JLabel label = new JLabel(caption);
        label.setFont(Theme.font(Font.PLAIN, 14));
        label.setForeground(Theme.MUTED);
        JLabel number = new JLabel(value);
        number.setFont(Theme.font(Font.BOLD, 14));
        number.setForeground(Theme.INK);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = index;
        left.weightx = 1;
        left.insets = new java.awt.Insets(5, 0, 5, 0);
        left.anchor = GridBagConstraints.WEST;
        rows.add(label, left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = index;
        right.insets = left.insets;
        right.anchor = GridBagConstraints.EAST;
        rows.add(number, right);
    }

    private static String pretty(String raw) {
        return raw.charAt(0) + raw.substring(1).toLowerCase(Locale.ROOT);
    }

    /** The estimate for a category at normal priority, asked of the model so the numbers are never copied here. */
    private static String baseDays(RequestCategory category) {
        return estimate(category, 1);
    }

    private static String estimate(RequestCategory category, int priority) {
        try {
            ServiceRequest preview = ServiceRequest.create(new Student("preview", "preview"),
                    category.name(), priority, "preview");
            return String.valueOf(preview.estimateDays());
        } catch (ValidationException problem) {
            return "-";
        }
    }

    private void updateEstimate() {
        estimateValue.setText(estimate((RequestCategory) categoryBox.getSelectedItem(),
                (Integer) prioritySpinner.getValue()));
    }

    void reload() {
        updateEstimate();
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        prioritySpinner.setValue(3);
        descriptionArea.setText("");
    }

    private void submit() {
        String id = idField.getText();
        String name = nameField.getText();
        RequestCategory category = (RequestCategory) categoryBox.getSelectedItem();
        Integer typedPriority = Ui.readWholeNumber(this, prioritySpinner, "Priority", 1, 5);
        if (typedPriority == null) return;
        int priority = typedPriority;
        String description = descriptionArea.getText();
        ctx.run(() -> {
            var request = ctx.service().submitRequest(id, name, category.name(), priority, description);
            return "Request " + request.getTicketNumber() + " saved for " + request.getStudent().getName()
                    + ". Estimated " + request.estimateDays() + " day(s).";
        }, message -> {
            JOptionPane.showMessageDialog(this, message, "Request saved", JOptionPane.INFORMATION_MESSAGE);
            ctx.setStatus(message);
            clearForm();
        });
    }
}
