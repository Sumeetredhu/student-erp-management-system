package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class instructors extends JFrame {

    private JTextField instructorIdField, nameField, departmentField;
    private JSpinner dateSpinner; // Built-in Swing date picker
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public instructors() {
        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Instructors Management                " + "Welcome " + loggedInUser);
        setSize(850, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel -------------------
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Instructor Details"));

        inputPanel.add(new JLabel("Instructor ID:"));
        instructorIdField = new JTextField();
        inputPanel.add(instructorIdField);

        inputPanel.add(new JLabel("Instructor Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Department:"));
        departmentField = new JTextField();
        inputPanel.add(departmentField);

        // -------- Date of Joining (Spinner) --------
        inputPanel.add(new JLabel("Date of Joining:"));
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        inputPanel.add(dateSpinner);

        // ------------------- Buttons -------------------
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        viewButton = new JButton("View All");
        clearButton = new JButton("Reset");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(clearButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // ------------------- Table -------------------
        tableModel = new DefaultTableModel(new String[]{"Instructor ID", "Name", "Department", "Date Joining"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ------------------- Table Click (Populate Fields) -------------------
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    instructorIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    departmentField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    try {
                        String dateStr = tableModel.getValueAt(selectedRow, 3).toString();
                        Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                        dateSpinner.setValue(date);
                    } catch (Exception ex) {
                        dateSpinner.setValue(new Date());
                    }
                }
            }
        });

        // ------------------- Actions -------------------
        addButton.addActionListener(e -> addInstructor());
        updateButton.addActionListener(e -> updateInstructor());
        deleteButton.addActionListener(e -> deleteInstructor());
        viewButton.addActionListener(e -> fetchInstructors());
        clearButton.addActionListener(e -> clearAll());

        setVisible(true);
    }

    // ------------------- Add Instructor -------------------
    private void addInstructor() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO instructors(instructor_id, department, instructor_name, date_joining, user_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, instructorIdField.getText().trim());
            stmt.setString(2, departmentField.getText().trim());
            stmt.setString(3, nameField.getText().trim());

            Date selectedDate = (Date) dateSpinner.getValue();
            String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(selectedDate);
            stmt.setString(4, dateStr);

            stmt.setString(5, loggedInUser.trim());
            stmt.executeUpdate();
            fetchInstructors();
            JOptionPane.showMessageDialog(this, "Instructor added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding instructor: " + ex.getMessage());
        }
    }

    // ------------------- Update Instructor -------------------
    private void updateInstructor() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE instructors SET department=?, instructor_name=?, date_joining=?, user_id=? WHERE instructor_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, departmentField.getText().trim());
            stmt.setString(2, nameField.getText().trim());

            Date selectedDate = (Date) dateSpinner.getValue();
            String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(selectedDate);
            stmt.setString(3, dateStr);

            stmt.setString(4, loggedInUser.trim());
            stmt.setString(5, instructorIdField.getText().trim());

            int rows = stmt.executeUpdate();
            fetchInstructors();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Instructor updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No instructor found with ID: " + instructorIdField.getText());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating instructor: " + ex.getMessage());
        }
    }

    // ------------------- Delete Instructor -------------------
    private void deleteInstructor() {
        String id = instructorIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Instructor ID to delete.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM instructors WHERE instructor_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, id);
            int rows = stmt.executeUpdate();
            fetchInstructors();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Instructor deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + id);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting instructor: " + ex.getMessage());
        }
    }

    // ------------------- Fetch Instructors -------------------
    private void fetchInstructors() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM instructors")) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("instructor_id"),
                        rs.getString("instructor_name"),
                        rs.getString("department"),
                        rs.getString("date_joining")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching instructors: " + ex.getMessage());
        }
    }

    private void clearAll() {
        instructorIdField.setText("");
        departmentField.setText("");
        nameField.setText("");
        dateSpinner.setValue(new Date()); // reset to today's date
    }

//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(instructors::new);
//    }
}