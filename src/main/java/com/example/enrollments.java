package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class enrollments extends JFrame {

    private JTextField enrollmentIdField, statusField;
    private JComboBox<String> studentIdField, sectionIdField;
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser="";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public enrollments() {

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Enrollments Management                "+"Welcome "+loggedInUser);
        setSize(850, 450);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));


        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Enrollment Details"));

        inputPanel.add(new JLabel("Enrollment ID:"));
        enrollmentIdField = new JTextField();
        inputPanel.add(enrollmentIdField);

        inputPanel.add(new JLabel("Student ID:"));
        studentIdField = new JComboBox<>();
        inputPanel.add(studentIdField);

        inputPanel.add(new JLabel("Section ID:"));
        sectionIdField = new JComboBox<>();
        inputPanel.add(sectionIdField);

        inputPanel.add(new JLabel("Status (Registered/Dropped):"));
        statusField = new JTextField();
        inputPanel.add(statusField);

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        viewButton = new JButton("View All");
        clearButton = new JButton("Reset");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // ------------------- Table -------------------
        tableModel = new DefaultTableModel(
                new String[]{"Enrollment ID", "Student ID", "Section ID", "Status"},
                0
        );
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    enrollmentIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    studentIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 1).toString());
                    sectionIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
                    statusField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                }
            }
        });


        addButton.addActionListener(e -> addEnrollment());
        updateButton.addActionListener(e -> updateEnrollment());
        deleteButton.addActionListener(e -> deleteEnrollment());
        viewButton.addActionListener(e -> fetchEnrollments());
        clearButton.addActionListener(e -> clearAll());


        fetchStudentsId();
        fetchSectionsId();

        setVisible(true);
    }


    private void addEnrollment() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            String selectedSection = sectionIdField.getSelectedItem().toString();


            String capacityCheck = "SELECT COUNT(*) AS count FROM enrollments WHERE section_id = ?";
            PreparedStatement capStmt = conn.prepareStatement(capacityCheck);
            capStmt.setString(1, selectedSection);
            ResultSet rs = capStmt.executeQuery();
            rs.next();
            int currentCount = rs.getInt("count");


            String capacityQuery = "SELECT capacity FROM sections WHERE section_id = ?";
            PreparedStatement capCheck = conn.prepareStatement(capacityQuery);
            capCheck.setString(1, selectedSection);
            ResultSet capRes = capCheck.executeQuery();
            capRes.next();
            int capacity = capRes.getInt("capacity");

            if (currentCount >= capacity) {
                JOptionPane.showMessageDialog(this, "Section is full! Enrollment not allowed.");
                return;
            }

            String sql = "INSERT INTO enrollments(enrollment_id, student_id, section_id, status) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, enrollmentIdField.getText().trim());
            stmt.setString(2, studentIdField.getSelectedItem().toString());
            stmt.setString(3, selectedSection);
            stmt.setString(4, statusField.getText().trim());

            stmt.executeUpdate();
            fetchEnrollments();
            JOptionPane.showMessageDialog(this, "Enrollment added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding enrollment: " + ex.getMessage());
        }
    }


    private void updateEnrollment() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE enrollments SET student_id=?, section_id=?, status=? WHERE enrollment_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentIdField.getSelectedItem().toString());
            stmt.setString(2, sectionIdField.getSelectedItem().toString());
            stmt.setString(3, statusField.getText().trim());
            stmt.setString(4, enrollmentIdField.getText().trim());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                fetchEnrollments();
                JOptionPane.showMessageDialog(this, "Enrollment updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No record found with this Enrollment ID.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating enrollment: " + ex.getMessage());
        }
    }


    private void deleteEnrollment() {
        String id = enrollmentIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Enrollment ID to delete.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM enrollments WHERE enrollment_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, id);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Enrollment deleted successfully!");
                fetchEnrollments();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + id);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting enrollment: " + ex.getMessage());
        }
    }


    private void fetchEnrollments() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM enrollments")) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("enrollment_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching enrollments: " + ex.getMessage());
        }
    }


    private void clearAll() {
        enrollmentIdField.setText("");
        studentIdField.setSelectedIndex(-1);
        sectionIdField.setSelectedIndex(-1);
        statusField.setText("");
    }


    private void fetchStudentsId() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT student_id FROM students")) {

            studentIdField.removeAllItems();
            while (rs.next()) {
                studentIdField.addItem(rs.getString("student_id"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching students: " + ex.getMessage());
        }
    }


    private void fetchSectionsId() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT section_id FROM sections")) {

            sectionIdField.removeAllItems();
            while (rs.next()) {
                sectionIdField.addItem(rs.getString("section_id"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching sections: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {

    }
}