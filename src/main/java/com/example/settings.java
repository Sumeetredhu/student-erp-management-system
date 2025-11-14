package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class settings extends JFrame {

    private JTextField settingIdField, keyField, valueField;
    private JButton addButton, updateButton, viewButton, toggleButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser="";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public settings() {
        setTitle("Maintenance Mode - Admin Settings");
        setSize(800, 450);
        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Instructors Management                "+"Welcome "+loggedInUser);
        setSize(850, 450);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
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

        addButton = new JButton("Add Setting");
        updateButton = new JButton("Update Setting");
        viewButton = new JButton("View All");
        toggleButton = new JButton("Toggle Maintenance");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(toggleButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // ------------------- Table -------------------
        tableModel = new DefaultTableModel(
                new String[]{"Setting ID", "Key", "Value"},
                0
        );
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ------------------- Actions -------------------
        addButton.addActionListener(e -> addSetting());
        updateButton.addActionListener(e -> updateSetting());
        viewButton.addActionListener(e -> fetchSettings());
        toggleButton.addActionListener(e -> toggleMaintenanceMode());

        setVisible(true);
    }

    // ------------------- Add Setting -------------------
    private void addSetting() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO settings(setting_id, key_data, value_data) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, settingIdField.getText().trim());
            stmt.setString(2, keyField.getText().trim());
            stmt.setString(3, valueField.getText().trim());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Setting added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding setting: " + ex.getMessage());
        }
    }

    // ------------------- Update Setting -------------------
    private void updateSetting() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE settings SET key_data=?, value_data=? WHERE setting_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, keyField.getText().trim());
            stmt.setString(2, valueField.getText().trim());
            stmt.setString(3, settingIdField.getText().trim());
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Setting updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + settingIdField.getText());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating setting: " + ex.getMessage());
        }
    }

    // ------------------- Fetch Settings -------------------
    private void fetchSettings() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM settings")) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("setting_id"),
                        rs.getString("key_data"),
                        rs.getString("value_data")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching settings: " + ex.getMessage());
        }
    }

    // ------------------- Toggle Maintenance Mode -------------------
    private void toggleMaintenanceMode() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT value_data FROM settings WHERE key_data='maintenance'";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                String currentValue = rs.getString("value_data");
                String newValue = currentValue.equalsIgnoreCase("ON") ? "OFF" : "ON";

                String updateSQL = "UPDATE settings SET value_data=? WHERE key_data='maintenance'";
                PreparedStatement ps = conn.prepareStatement(updateSQL);
                ps.setString(1, newValue);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Maintenance Mode switched to: " + newValue);
            } else {
                JOptionPane.showMessageDialog(this, "Maintenance setting not found. Please add it first.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error toggling maintenance: " + ex.getMessage());
        }
    }

//    public static void main(String[] args) {
//    }
}
