import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Electricity Bill Calculator GUI
 * Demonstrates Java AWT, Swing, event handling, and layout managers.
 */
public class ElectricityBillCalculatorGUI extends JFrame {

    // ---- Tariff configuration (demo values, not real utility rates) ----
    private static final double ELECTRICITY_DUTY_RATE = 0.05; // 5% of energy charges

    /** Slab upper limits (units) per category. The last slab is open-ended. */
    private static final int[][] SLAB_LIMITS = {
            {100, 200, 300},   // Domestic
            {100, 300},        // Commercial
            {500}              // Industrial
    };
    /** Rate (₹ per unit) for each slab, one more entry than the limits. */
    private static final double[][] SLAB_RATES = {
            {3.50, 5.00, 7.00, 9.00},
            {6.50, 8.00, 10.00},
            {7.00, 9.00}
    };
    private static final double[] FIXED_CHARGES = {50.00, 150.00, 400.00};
    private static final String[] CATEGORIES = {"Domestic", "Commercial", "Industrial"};

    private JTextField nameField;
    private JTextField consumerNoField;
    private JComboBox<String> categoryBox;
    private JTextField previousField;
    private JTextField currentField;
    private JTextArea billArea;
    private JLabel unitsLabel;
    private JLabel totalLabel;
    private DefaultTableModel tableModel;

    public ElectricityBillCalculatorGUI() {
        setTitle("Electricity Bill Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 840);
        setMinimumSize(new Dimension(960, 800));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        root.setBackground(new Color(245, 247, 242));
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createCenterPanel(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);

        clearBill();
    }

    // ------------------------------------------------------------ UI building
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18, 88, 72));
        header.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("\u26A1 POWER GRID ELECTRICITY BOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Electricity Bill Calculator \u2022 Slab-based Tariff");
        subtitle.setForeground(new Color(210, 236, 228));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitle);

        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);
        center.add(createSummaryPanel(), BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 15, 0));
        lower.setOpaque(false);
        lower.add(createInputPanel());
        lower.add(createBillPanel());
        center.add(lower, BorderLayout.CENTER);

        center.add(createHistoryPanel(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new GridLayout(1, 3, 10, 5));

        panel.add(infoLabel("TARIFF CATEGORIES", "Domestic \u2022 Commercial \u2022 Industrial"));
        panel.add(infoLabel("ELECTRICITY DUTY", "5% on energy charges"));

        JPanel totalPanel = new JPanel();
        totalPanel.setOpaque(false);
        totalPanel.setLayout(new BoxLayout(totalPanel, BoxLayout.Y_AXIS));
        JLabel caption = new JLabel("LATEST BILL AMOUNT");
        caption.setForeground(new Color(95, 108, 122));
        caption.setFont(new Font("SansSerif", Font.BOLD, 11));
        totalLabel = new JLabel();
        totalLabel.setForeground(new Color(20, 130, 85));
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        unitsLabel = new JLabel();
        unitsLabel.setForeground(new Color(95, 108, 122));
        unitsLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        totalPanel.add(caption);
        totalPanel.add(Box.createVerticalStrut(6));
        totalPanel.add(totalLabel);
        totalPanel.add(unitsLabel);
        panel.add(totalPanel);
        return panel;
    }

    private JLabel infoLabel(String heading, String value) {
        return new JLabel("<html><div style='font-size:10px;color:#5f6c7a;font-weight:bold;'>"
                + heading + "</div><div style='font-size:12px;color:#243447;margin-top:8px;'>"
                + value + "</div></html>");
    }

    private JPanel createInputPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(10, 12));
        panel.add(sectionTitle("Consumer & Meter Details"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridwidth = 2;
        gbc.gridx = 0;

        nameField = new JTextField();
        consumerNoField = new JTextField();
        categoryBox = new JComboBox<>(CATEGORIES);
        previousField = new JTextField();
        currentField = new JTextField();

        int row = 0;
        row = addRow(form, gbc, row, "Consumer Name", nameField);
        row = addRow(form, gbc, row, "Consumer Number", consumerNoField);
        row = addRow(form, gbc, row, "Connection Category", categoryBox);
        row = addRow(form, gbc, row, "Previous Meter Reading (units)", previousField);
        addRow(form, gbc, row, "Current Meter Reading (units)", currentField);

        JButton calculateButton = new JButton("Calculate Bill");
        styleButton(calculateButton, new Color(18, 120, 96), Color.WHITE);
        calculateButton.addActionListener(e -> calculateBill());

        JButton clearButton = new JButton("Clear");
        styleButton(clearButton, new Color(230, 234, 238), new Color(40, 52, 66));
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(calculateButton);
        buttons.add(clearButton);

        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private int addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(new Color(65, 78, 92));
        gbc.gridy = row++;
        form.add(l, gbc);

        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(180, 32));
        gbc.gridy = row++;
        form.add(field, gbc);
        return row;
    }

    private void styleButton(JButton b, Color bg, Color fg) {
        b.setFocusPainted(false);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(11, 12, 11, 12));
    }

    private JPanel createBillPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(8, 12));
        panel.add(sectionTitle("Bill Breakdown"), BorderLayout.NORTH);

        billArea = new JTextArea();
        billArea.setEditable(false);
        billArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        billArea.setBackground(new Color(250, 251, 248));
        billArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(billArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(8, 8));
        panel.add(sectionTitle("Billing History (this session)"), BorderLayout.NORTH);

        String[] columns = {"Date & Time", "Consumer", "Consumer No.", "Category", "Units", "Total (\u20B9)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setFillsViewportHeight(true);

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(100, 100));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel note = new JLabel("Demo application \u2014 tariff rates are illustrative and records are kept only while the program runs.");
        note.setForeground(new Color(105, 116, 128));
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> dispose());
        footer.add(note, BorderLayout.CENTER);
        footer.add(exitButton, BorderLayout.EAST);
        return footer;
    }

    private JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 231, 238)),
                new EmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(new Color(35, 52, 71));
        return label;
    }

    // ------------------------------------------------------------ Logic
    private void calculateBill() {
        String name = nameField.getText().trim();
        String consumerNo = consumerNoField.getText().trim();
        int category = categoryBox.getSelectedIndex();

        if (name.isEmpty()) {
            showError("Please enter the consumer name.", nameField);
            return;
        }
        if (consumerNo.isEmpty()) {
            showError("Please enter the consumer number.", consumerNoField);
            return;
        }

        double previous = parseReading(previousField, "previous");
        if (Double.isNaN(previous)) return;
        double current = parseReading(currentField, "current");
        if (Double.isNaN(current)) return;

        if (current < previous) {
            showError("Current reading cannot be less than the previous reading.", currentField);
            return;
        }

        double units = current - previous;
        if (units == 0) {
            showError("No units consumed. Current reading equals previous reading.", currentField);
            return;
        }

        // Slab-wise energy charge
        int[] limits = SLAB_LIMITS[category];
        double[] rates = SLAB_RATES[category];
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Consumer   : %s%n", name));
        sb.append(String.format("Consumer No: %s%n", consumerNo));
        sb.append(String.format("Category   : %s%n", CATEGORIES[category]));
        sb.append(String.format("Reading    : %.2f -> %.2f%n", previous, current));
        sb.append(String.format("Units Used : %.2f%n", units));
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-18s %8s %7s %9s%n", "Slab", "Units", "Rate", "Amount"));
        sb.append("--------------------------------------------\n");

        double remaining = units;
        double lowerBound = 0;
        double energyCharge = 0;
        for (int i = 0; i < rates.length && remaining > 0; i++) {
            boolean lastSlab = (i == limits.length);
            double slabSize = lastSlab ? Double.MAX_VALUE : limits[i] - lowerBound;
            double slabUnits = Math.min(remaining, slabSize);
            double amount = slabUnits * rates[i];
            String slabName = lastSlab
                    ? String.format("Above %d", (int) lowerBound)
                    : String.format("%d - %d", (int) lowerBound + 1, limits[i]);
            sb.append(String.format("%-18s %8.2f %7.2f %9.2f%n", slabName, slabUnits, rates[i], amount));
            energyCharge += amount;
            remaining -= slabUnits;
            if (!lastSlab) lowerBound = limits[i];
        }

        double fixedCharge = FIXED_CHARGES[category];
        double duty = energyCharge * ELECTRICITY_DUTY_RATE;
        double total = energyCharge + fixedCharge + duty;

        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-28s %14.2f%n", "Energy Charges (\u20B9)", energyCharge));
        sb.append(String.format("%-28s %14.2f%n", "Fixed Charges (\u20B9)", fixedCharge));
        sb.append(String.format("%-28s %14.2f%n", "Electricity Duty 5% (\u20B9)", duty));
        sb.append("============================================\n");
        sb.append(String.format("%-28s %14.2f%n", "TOTAL PAYABLE (\u20B9)", total));

        billArea.setText(sb.toString());
        billArea.setCaretPosition(0);
        totalLabel.setText(String.format("\u20B9 %.2f", total));
        unitsLabel.setText(String.format("%.2f units consumed", units));

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        tableModel.insertRow(0, new Object[]{timestamp, name, consumerNo, CATEGORIES[category],
                String.format("%.2f", units), String.format("%.2f", total)});

        JOptionPane.showMessageDialog(this,
                String.format("Bill generated successfully!%nUnits consumed: %.2f%nTotal payable: \u20B9 %.2f", units, total),
                "Bill Calculated", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Returns the parsed reading, or NaN after showing an error. */
    private double parseReading(JTextField field, String label) {
        String raw = field.getText().trim();
        if (raw.isEmpty()) {
            showError("Please enter the " + label + " meter reading.", field);
            return Double.NaN;
        }
        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException ex) {
            showError("Enter a valid numeric " + label + " reading.", field);
            return Double.NaN;
        }
        if (!Double.isFinite(value) || value < 0) {
            showError("The " + label + " reading cannot be negative.", field);
            return Double.NaN;
        }
        return value;
    }

    private void clearForm() {
        nameField.setText("");
        consumerNoField.setText("");
        categoryBox.setSelectedIndex(0);
        previousField.setText("");
        currentField.setText("");
        clearBill();
        nameField.requestFocus();
    }

    private void clearBill() {
        billArea.setText("\n  Enter the meter details and click\n  'Calculate Bill' to see the breakdown.");
        totalLabel.setText("\u20B9 0.00");
        unitsLabel.setText("No bill generated yet");
    }

    private void showError(String message, JComponent focusTarget) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
        focusTarget.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to the default Swing look and feel.
            }
            new ElectricityBillCalculatorGUI().setVisible(true);
        });
    }
}
