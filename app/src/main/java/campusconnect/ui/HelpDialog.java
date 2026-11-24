package campusconnect.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

/**
 * The user guide: a list of topics on the left and the selected topic on the right. It only shows text; it contains
 * no program logic. It stays open while the person uses the program, so they can read and try at the same time.
 */
final class HelpDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static HelpDialog open;

    private final JScrollPane scroll = new JScrollPane(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    private final transient Map<String, Supplier<JComponent[]>> topics = topics();

    private HelpDialog(Frame owner) {
        super(owner, "User guide", false);
        JList<String> list = new JList<>(topics.keySet().toArray(new String[0]));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(40);
        list.setBackground(Theme.CARD);
        list.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        list.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean selected,
                    boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(l, value, index, false, false);
                Color[] on = Theme.pill("good");
                label.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 14));
                label.setBackground(selected ? on[0] : Theme.CARD);
                label.setForeground(selected ? on[1] : Theme.INK);
                label.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));
                label.setOpaque(true);
                return label;
            }
        });
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedValue() != null) showTopic(list.getSelectedValue());
        });
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.CARD);
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE));
        JLabel head = new JLabel("User guide");
        head.setFont(Theme.font(Font.BOLD, 16));
        head.setForeground(Theme.INK);
        head.setBorder(BorderFactory.createEmptyBorder(18, 22, 6, 10));
        side.add(head, BorderLayout.NORTH);
        side.add(list, BorderLayout.CENTER);
        side.setPreferredSize(new Dimension(210, 600));

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(680, 600));

        ModernButton close = new ModernButton("Close", ModernButton.Kind.PRIMARY);
        close.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 10));
        bottom.setBackground(Theme.CARD);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE));
        bottom.add(close);

        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(side, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        list.setSelectedIndex(0);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Opens the guide, or brings it to the front if it is already open. */
    static void show(Component parent) {
        if (open != null && open.isDisplayable()) {
            open.toFront();
            return;
        }
        Frame owner = parent == null ? null : (Frame) SwingUtilities.getAncestorOfClass(Frame.class, parent);
        if (owner == null && parent instanceof Frame frame) owner = frame;
        open = new HelpDialog(owner);
        open.setVisible(true);
    }

    private void showTopic(String name) {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Theme.BG);
        body.setBorder(BorderFactory.createEmptyBorder(22, 26, 12, 26));
        JLabel heading = new JLabel(name);
        heading.setFont(Theme.font(Font.BOLD, 22));
        heading.setForeground(Theme.INK);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        body.add(heading);
        body.add(javax.swing.Box.createVerticalStrut(14));
        for (JComponent card : topics.get(name).get()) {
            body.add(card);
            body.add(javax.swing.Box.createVerticalStrut(14));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BG);
        wrap.add(body, BorderLayout.NORTH);
        scroll.setViewportView(wrap);
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    // ------------------------------------------------------------------ the guide text

    private static Map<String, Supplier<JComponent[]>> topics() {
        Map<String, Supplier<JComponent[]>> t = new LinkedHashMap<>();
        t.put("Getting started", () -> cards(
            card("The four screens", grid(new String[] {"Screen", "Use it to"},
                    new String[] {"Dashboard", "See the numbers at a glance and jump to common jobs"},
                    new String[] {"Requests", "Search, filter and sort requests, then act on one"},
                    new String[] {"New Request", "Submit a service request for a student"},
                    new String[] {"Summary", "See counts, the average estimate and the top-priority request"}),
                notes("Click a name in the sidebar on the left. The three-line button at the top opens and closes the sidebar.")),
            card("Try it in two minutes", howTo(
                    "Choose File > Load sample data. This adds example requests.",
                    "Open Requests and click Process Next. The most urgent pending request moves to IN_PROGRESS.",
                    "Select it and click Mark Completed.",
                    "Open Summary and click Refresh Summary to see the numbers change.")),
            card("Good to know", notes(
                    "The line at the bottom of the window tells you what happened with your last action.",
                    "Help > Rules in effect shows estimates and status rules. Settings (the gear at the bottom of the sidebar) switches between light and dark mode."))));
        t.put("New Request", () -> cards(
            card("Submit a request", howTo(
                    "Enter the Student ID and the Student name.",
                    "Choose the Category and set the Priority from 1 (lowest) to 5 (highest).",
                    "Type a Description.",
                    "Click Submit Request. A message shows the new ticket number."),
                    notes("Priority must be a whole number from 1 to 5. Anything else shows a message and nothing is saved.",
                          "The Estimated time on the right updates as you choose. Click Clear Form to start again."))));
        t.put("Requests", () -> cards(
            card("Find a request", notes(
                    "Type part of a ticket number, student or description and click Search.",
                    "Filter by Status or Category, and use Sort by to change the order.",
                    "Refresh reloads the table.")),
            card("Work on a request", howTo(
                    "Click a request in the table. Its details appear under Selected request.",
                    "Click Mark In Progress when work starts, then Mark Completed when it is done.",
                    "Delete Selected removes the request after you confirm. This cannot be undone."),
                    notes("A request moves one step at a time: PENDING, then IN_PROGRESS, then COMPLETED.")),
            card("Process Next", notes(
                    "Click it to take the pending request with the highest priority, or the earliest entered if tied.",
                    "That request moves to IN_PROGRESS. It does not need to be selected first."))));
        t.put("Summary", () -> cards(
            card("Summary", notes(
                    "Shows the total requests, requests by category and by status, the average estimated days and the highest-priority request.",
                    "Click Refresh Summary after you make changes."))));
        t.put("Saving and problems", () -> cards(
            card("Where your data is kept", notes(
                    "With the database connected, everything is saved in MariaDB and is there the next time you open the program.",
                    "In TEMPORARY memory mode, shown in the window title, nothing is saved. Everything is lost when you close the program.")),
            card("If something looks wrong", grid(new String[] {"What you see", "What to do"},
                    new String[] {"A message says nothing was saved", "Read it, fix the value it mentions, and try again"},
                    new String[] {"Database problem", "Start MySQL in XAMPP, then click Refresh"},
                    new String[] {"Data is gone", "You were in temporary mode. Check the window title"},
                    new String[] {"A ticket number is missing", "Deleted ticket numbers are never reused"}))));
        return t;
    }

    // ------------------------------------------------------------------ small building blocks

    private static JComponent[] cards(JComponent... cards) {
        return cards;
    }

    private static JComponent card(String heading, JComponent... parts) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            parts[i].setAlignmentX(LEFT_ALIGNMENT);
            panel.add(parts[i]);
            if (i < parts.length - 1) panel.add(javax.swing.Box.createVerticalStrut(10));
        }
        return RulesDialog.section(heading, panel);
    }

    private static JComponent notes(String... lines) {
        return RulesDialog.notes(lines);
    }

    private static JComponent grid(String[] head, String[]... rows) {
        return RulesDialog.grid(head, rows);
    }

    /** Numbered steps to follow in order. */
    private static JComponent howTo(String... steps) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        for (int i = 0; i < steps.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.anchor = GridBagConstraints.NORTHWEST;
            c.insets = new java.awt.Insets(4, 0, 4, 10);
            panel.add(new RulesDialog.Pill(String.valueOf(i + 1), "other"), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new java.awt.Insets(4, 0, 4, 0);
            panel.add(RulesDialog.text(steps[i], Theme.INK, 14, Font.PLAIN), c);
        }
        return panel;
    }
}
