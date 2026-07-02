// Save as: com/example/ui/settings.java
package com.example.ui;

import com.example.UserSession;
import com.example.domain.SettingGetSet;
import com.example.service.SettingHelpingServ;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class settings_Interface extends JFrame {

    private JTextField settingIdField, keyField, valueField;
    private JButton addButton, updateButton, viewButton, toggleButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    // The UI only knows about the Service layer
    private SettingHelpingServ settingService;

    public settings_Interface() {
        this.settingService = new SettingHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Maintenance Mode - Admin Settings                " + "Welcome " + loggedInUser);
        setSize(850, 450);

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel -------------------
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Settings Management"));

        inputPanel.add(new JLabel("Setting ID:"));
        settingIdField = new JTextField();
        inputPanel.add(settingIdField);

        inputPanel.add(new JLabel("Key Data (e.g. maintenance):"));
        keyField = new JTextField();
        inputPanel.add(keyField);

        inputPanel.add(new JLabel("Value Data (ON/OFF):"));
        valueField = new JTextField();
        inputPanel.add(valueField);

        // --- Standard Buttons ---
        addButton = new JButton("Add Setting");
        updateButton = new JButton("Update Setting");
        viewButton = new JButton("View All");

        // --- POP-OUT Toggle Button ---
        toggleButton = new JButton("TOGGLE MAINTENANCE");
        // Vibrant Red-Orange color
        toggleButton.setBackground(new Color(255, 69, 0));
        toggleButton.setForeground(Color.WHITE);
        // Bold Font
        toggleButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        // Remove border/focus for a cleaner "flat" look
        toggleButton.setFocusPainted(false);
        toggleButton.setBorderPainted(false);
        toggleButton.setOpaque(true); // Required for background color on some systems

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(toggleButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // ------------------- Table -------------------
        tableModel = new DefaultTableModel(new String[]{"Setting ID", "Key", "Value"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ------------------- Actions -------------------
        addButton.addActionListener(e -> addSetting());
        updateButton.addActionListener(e -> updateSetting());
        viewButton.addActionListener(e -> fetchSettings());
        toggleButton.addActionListener(e -> toggleMaintenanceMode());

        // --- Load data on start ---
        fetchSettings();
        setVisible(true);
    }

    // ------------------- Add Setting -------------------
    private void addSetting() {
        try {
            String id = settingIdField.getText().trim();
            String key = keyField.getText().trim();
            String value = valueField.getText().trim();

            settingService.addSetting(id, key, value);

            JOptionPane.showMessageDialog(this, "Setting added successfully!");
            fetchSettings();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding setting: " + ex.getMessage());
        }
    }

    // ------------------- Update Setting -------------------
    private void updateSetting() {
        try {
            String id = settingIdField.getText().trim();
            String key = keyField.getText().trim();
            String value = valueField.getText().trim();

            boolean success = settingService.updateSetting(id, key, value);

            if (success) {
                JOptionPane.showMessageDialog(this, "Setting updated successfully!");
                fetchSettings();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + id);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating setting: " + ex.getMessage());
        }
    }

    // ------------------- Fetch Settings -------------------
    private void fetchSettings() {
        try {
            tableModel.setRowCount(0);

            List<SettingGetSet> settings = settingService.getAllSettings();

            for (SettingGetSet s : settings) {
                tableModel.addRow(new Object[]{
                        s.getSettingId(),
                        s.getKey(),
                        s.getValue()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching settings: " + ex.getMessage());
        }
    }

    // ------------------- Toggle Maintenance Mode -------------------
    private void toggleMaintenanceMode() {
        try {
            String resultMessage = settingService.toggleMaintenanceMode();
            JOptionPane.showMessageDialog(this, resultMessage);
            fetchSettings(); // Refresh table
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error toggling maintenance: " + ex.getMessage());
        }
    }
}