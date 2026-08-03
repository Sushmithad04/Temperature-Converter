package com.tempconverter.gui;

import com.tempconverter.model.ConversionRecord;
import com.tempconverter.model.TemperatureUnit;
import com.tempconverter.service.TemperatureConverterService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Modern Swing Desktop Graphical User Interface for Temperature Converter Platform.
 */
public class TemperatureConverterGUI extends JFrame {

    private final TemperatureConverterService service;

    // GUI Components
    private JTextField inputField;
    private JComboBox<TemperatureUnit> sourceUnitCombo;
    private JComboBox<TemperatureUnit> targetUnitCombo;
    private JLabel resultValueLabel;
    private JLabel resultUnitLabel;
    private JLabel formulaLabel;
    private JLabel statusLabel;
    private JProgressBar visualGauge;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    // Palette Colors
    private static final Color BG_DARK = new Color(24, 28, 36);
    private static final Color CARD_BG = new Color(34, 40, 49);
    private static final Color ACCENT_BLUE = new Color(41, 128, 185);
    private static final Color ACCENT_GREEN = new Color(39, 174, 96);
    private static final Color ACCENT_RED = new Color(231, 76, 60);
    private static final Color TEXT_PRIMARY = new Color(240, 240, 240);
    private static final Color TEXT_MUTED = new Color(160, 170, 185);

    public TemperatureConverterGUI(TemperatureConverterService service) {
        this.service = service;
        initUI();
    }

    private void initUI() {
        setTitle("ThermoConvert - Modern Java Temperature Platform");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 680);
        setMinimumSize(new Dimension(750, 600));
        setLocationRelativeTo(null);

        // Apply dark background
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(15, 15));

        // Header Panel
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Main Center Panel (Converter + History)
        JPanel mainContent = new JPanel(new GridLayout(2, 1, 15, 15));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(0, 20, 20, 20));

        mainContent.add(createConverterCard());
        mainContent.add(createHistoryCard());

        add(mainContent, BorderLayout.CENTER);

        // Initial trigger
        updateConversion();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD_BG);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("🌡️ THERMO-CONVERT PLATFORM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Bidirectional Conversion • Physical Limits • History Log");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MUTED);

        JPanel titleContainer = new JPanel(new GridLayout(2, 1, 2, 2));
        titleContainer.setOpaque(false);
        titleContainer.add(titleLabel);
        titleContainer.add(subtitleLabel);

        header.add(titleContainer, BorderLayout.WEST);
        return header;
    }

    private JPanel createConverterCard() {
        JPanel card = new JPanel(new BorderLayout(15, 15));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 58, 70), 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        // Top Row: Controls (Input, Source Unit, Swap Button, Target Unit)
        JPanel controlsPanel = new JPanel(new GridBagLayout());
        controlsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Input Field
        JLabel inputLabel = new JLabel("Input Temperature:");
        inputLabel.setForeground(TEXT_MUTED);
        inputLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        inputField = new JTextField("0", 8);
        inputField.setFont(new Font("Segoe UI", Font.BOLD, 18));
        inputField.setBackground(new Color(20, 24, 30));
        inputField.setForeground(TEXT_PRIMARY);
        inputField.setCaretColor(TEXT_PRIMARY);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_BLUE, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        inputField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateConversion(); }
            public void removeUpdate(DocumentEvent e) { updateConversion(); }
            public void changedUpdate(DocumentEvent e) { updateConversion(); }
        });

        // Unit Dropdowns
        sourceUnitCombo = new JComboBox<>(TemperatureUnit.values());
        targetUnitCombo = new JComboBox<>(TemperatureUnit.values());
        targetUnitCombo.setSelectedItem(TemperatureUnit.FAHRENHEIT);

        styleComboBox(sourceUnitCombo);
        styleComboBox(targetUnitCombo);

        sourceUnitCombo.addActionListener(e -> updateConversion());
        targetUnitCombo.addActionListener(e -> updateConversion());

        // Swap Button
        JButton swapBtn = new JButton("⇄ Swap");
        swapBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        swapBtn.setBackground(new Color(50, 60, 75));
        swapBtn.setForeground(TEXT_PRIMARY);
        swapBtn.setFocusPainted(false);
        swapBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        swapBtn.addActionListener(e -> {
            TemperatureUnit temp = (TemperatureUnit) sourceUnitCombo.getSelectedItem();
            sourceUnitCombo.setSelectedItem(targetUnitCombo.getSelectedItem());
            targetUnitCombo.setSelectedItem(temp);
        });

        // Grid Layout assembly
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        controlsPanel.add(inputLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        controlsPanel.add(inputField, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.25;
        controlsPanel.add(sourceUnitCombo, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.15;
        controlsPanel.add(swapBtn, gbc);

        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.3;
        controlsPanel.add(targetUnitCombo, gbc);

        // Center Output Display Card
        JPanel displayBox = new JPanel(new BorderLayout());
        displayBox.setBackground(new Color(22, 26, 33));
        displayBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 53, 65), 1),
                new EmptyBorder(12, 15, 12, 15)
        ));

        resultValueLabel = new JLabel("32.00", SwingConstants.CENTER);
        resultValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        resultValueLabel.setForeground(ACCENT_GREEN);

        resultUnitLabel = new JLabel("°F", SwingConstants.LEFT);
        resultUnitLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        resultUnitLabel.setForeground(TEXT_MUTED);

        formulaLabel = new JLabel("Formula: °F = (°C × 9/5) + 32", SwingConstants.CENTER);
        formulaLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        formulaLabel.setForeground(TEXT_MUTED);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(ACCENT_RED);

        displayBox.add(resultValueLabel, BorderLayout.CENTER);
        displayBox.add(resultUnitLabel, BorderLayout.EAST);
        displayBox.add(formulaLabel, BorderLayout.SOUTH);

        // Preset Toolbar & Visual Thermometer Bar
        JPanel bottomBar = new JPanel(new BorderLayout(10, 10));
        bottomBar.setOpaque(false);

        JPanel presetsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        presetsPanel.setOpaque(false);
        JLabel presetLabel = new JLabel("Presets:");
        presetLabel.setForeground(TEXT_MUTED);
        presetLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        presetsPanel.add(presetLabel);

        presetsPanel.add(createPresetButton("🧊 Freezing (0°C)", 0.0, TemperatureUnit.CELSIUS));
        presetsPanel.add(createPresetButton("🏠 Room (20°C)", 20.0, TemperatureUnit.CELSIUS));
        presetsPanel.add(createPresetButton("🌡️ Body (37°C)", 37.0, TemperatureUnit.CELSIUS));
        presetsPanel.add(createPresetButton("♨️ Boiling (100°C)", 100.0, TemperatureUnit.CELSIUS));

        // Visual gauge
        visualGauge = new JProgressBar(-50, 150);
        visualGauge.setValue(0);
        visualGauge.setStringPainted(true);
        visualGauge.setString("Thermal Scale");
        visualGauge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        visualGauge.setForeground(ACCENT_BLUE);
        visualGauge.setBackground(new Color(20, 24, 30));

        bottomBar.add(presetsPanel, BorderLayout.WEST);
        bottomBar.add(statusLabel, BorderLayout.CENTER);
        bottomBar.add(visualGauge, BorderLayout.EAST);

        card.add(controlsPanel, BorderLayout.NORTH);
        card.add(displayBox, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createHistoryCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 58, 70), 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        // History Header
        JPanel historyHeader = new JPanel(new BorderLayout());
        historyHeader.setOpaque(false);

        JLabel historyTitle = new JLabel("📜 Conversion History Log");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        historyTitle.setForeground(TEXT_PRIMARY);

        JButton clearBtn = new JButton("Clear Log");
        clearBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearBtn.setBackground(new Color(60, 40, 45));
        clearBtn.setForeground(ACCENT_RED);
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> {
            service.clearHistory();
            refreshHistoryTable();
        });

        historyHeader.add(historyTitle, BorderLayout.WEST);
        historyHeader.add(clearBtn, BorderLayout.EAST);

        // History Table Setup
        String[] columns = {"Timestamp", "Input", "Converted Result", "Formula Applied"};
        historyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyTableModel);
        historyTable.setBackground(new Color(22, 26, 33));
        historyTable.setForeground(TEXT_PRIMARY);
        historyTable.setGridColor(new Color(45, 53, 65));
        historyTable.setRowHeight(24);
        historyTable.getTableHeader().setBackground(new Color(30, 36, 46));
        historyTable.getTableHeader().setForeground(TEXT_MUTED);
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.getViewport().setBackground(new Color(22, 26, 33));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 53, 65), 1));

        card.add(historyHeader, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private void styleComboBox(JComboBox<TemperatureUnit> combo) {
        combo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        combo.setBackground(new Color(28, 34, 44));
        combo.setForeground(TEXT_PRIMARY);
    }

    private JButton createPresetButton(String label, double val, TemperatureUnit unit) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(new Color(42, 50, 64));
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            sourceUnitCombo.setSelectedItem(unit);
            inputField.setText(String.valueOf(val));
        });
        return btn;
    }

    private void updateConversion() {
        statusLabel.setText(" ");
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            resultValueLabel.setText("--");
            return;
        }

        try {
            double inputVal = Double.parseDouble(text);
            TemperatureUnit src = (TemperatureUnit) sourceUnitCombo.getSelectedItem();
            TemperatureUnit tgt = (TemperatureUnit) targetUnitCombo.getSelectedItem();

            if (src != null && tgt != null) {
                double result = service.convert(inputVal, src, tgt);

                resultValueLabel.setText(String.format("%.2f", result));
                resultUnitLabel.setText(tgt.getSymbol());
                formulaLabel.setText("Formula: " + service.getFormulaString(src, tgt));

                // Update thermal scale bar (converted to Celsius equivalent)
                double celsius = src.toCelsius(inputVal);
                int gaugeVal = Math.min(150, Math.max(-50, (int) celsius));
                visualGauge.setValue(gaugeVal);
                visualGauge.setString(String.format("%.1f °C Equivalent", celsius));

                if (celsius < 0) {
                    visualGauge.setForeground(new Color(52, 152, 219)); // Cold blue
                } else if (celsius > 37) {
                    visualGauge.setForeground(new Color(231, 76, 60)); // Warm red
                } else {
                    visualGauge.setForeground(ACCENT_GREEN); // Moderate green
                }

                refreshHistoryTable();
            }
        } catch (NumberFormatException ex) {
            resultValueLabel.setText("--");
            statusLabel.setText("Invalid numeric value");
        } catch (IllegalArgumentException ex) {
            resultValueLabel.setText("--");
            statusLabel.setText(ex.getMessage());
        }
    }

    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        for (ConversionRecord record : service.getHistory()) {
            historyTableModel.insertRow(0, new Object[]{
                    record.getFormattedTimestamp(),
                    String.format("%.2f %s", record.inputValue(), record.sourceUnit().getSymbol()),
                    String.format("%.2f %s", record.resultValue(), record.targetUnit().getSymbol()),
                    record.formulaUsed()
            });
        }
    }
}
