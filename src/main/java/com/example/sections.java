package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class sections extends JFrame {

    private JTextField sectionIdField, dayTimeField, capacityField, semesterField, yearField;
    private JComboBox<String> courseIdField, instructorIdField;
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser="";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public sections() {

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Sections Management                "+"Welcome "+loggedInUser);
        setSize(850, 450);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));


        JPanel inputPanel = new JPanel(new GridLayout(8, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Section Details"));

        inputPanel.add(new JLabel("Section ID:"));
        sectionIdField = new JTextField();
        inputPanel.add(sectionIdField);

        inputPanel.add(new JLabel("Course ID:"));
        courseIdField = new JComboBox<>();
        inputPanel.add(courseIdField);

        inputPanel.add(new JLabel("Instructor ID:"));
        instructorIdField = new JComboBox<>();
        inputPanel.add(instructorIdField);

        inputPanel.add(new JLabel("Day & Time:"));
        dayTimeField = new JTextField();
        inputPanel.add(dayTimeField);

        inputPanel.add(new JLabel("Capacity:"));
        capacityField = new JTextField();
        inputPanel.add(capacityField);

        inputPanel.add(new JLabel("Semester:"));
        semesterField = new JTextField();
        inputPanel.add(semesterField);

        inputPanel.add(new JLabel("Year:"));
        yearField = new JTextField();
        inputPanel.add(yearField);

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


        tableModel = new DefaultTableModel(
                new String[]{"Section ID", "Course ID", "Instructor ID", "Day & Time", "Capacity", "Semester", "Year"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    sectionIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    courseIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 1).toString());
                    instructorIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
                    dayTimeField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    capacityField.setText(tableModel.getValueAt(selectedRow, 4).toString());
                    semesterField.setText(tableModel.getValueAt(selectedRow, 5).toString());
                    yearField.setText(tableModel.getValueAt(selectedRow, 6).toString());
                }
            }
        });


        fetchCourseIds();
        fetchInstructorIds();
        addButton.addActionListener(e -> addSection());
        updateButton.addActionListener(e -> updateSection());
        deleteButton.addActionListener(e -> deleteSection());
        viewButton.addActionListener(e -> fetchSections());
        clearButton.addActionListener(e -> clearAll());

        setVisible(true);
    }

    private void addSection() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO sections(section_id, course_id, instructor_id, day_time, capacity, semester, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, sectionIdField.getText().trim());
            stmt.setString(2, courseIdField.getSelectedItem().toString());
            stmt.setString(3, instructorIdField.getSelectedItem().toString());
            stmt.setString(4, dayTimeField.getText().trim());
            stmt.setString(5, capacityField.getText().trim());
            stmt.setString(6, semesterField.getText().trim());
            stmt.setInt(7, Integer.parseInt(yearField.getText().trim()));

            stmt.executeUpdate();
            fetchSections();
            JOptionPane.showMessageDialog(this, "Section added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding section: " + ex.getMessage());
        }
    }

    private void updateSection() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE sections SET course_id=?, instructor_id=?, day_time=?, capacity=?, semester=?, year=? WHERE section_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, courseIdField.getSelectedItem().toString());
            stmt.setString(2, instructorIdField.getSelectedItem().toString());
            stmt.setString(3, dayTimeField.getText().trim());
            stmt.setString(4, capacityField.getText().trim());
            stmt.setString(5, semesterField.getText().trim());
            stmt.setInt(6, Integer.parseInt(yearField.getText().trim()));
            stmt.setString(7, sectionIdField.getText().trim());

            int rows = stmt.executeUpdate();
            fetchSections();
            JOptionPane.showMessageDialog(this, rows > 0 ? "Section updated successfully!" : "No section found!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating section: " + ex.getMessage());
        }
    }

    private void deleteSection() {
        String id = sectionIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Section ID to delete.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM sections WHERE section_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, id);
            stmt.executeUpdate();
            fetchSections();
            JOptionPane.showMessageDialog(this, "Section deleted!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting section: " + ex.getMessage());
        }
    }

    private void fetchSections() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM sections")) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("section_id"),
                        rs.getString("course_id"),
                        rs.getString("instructor_id"),
                        rs.getString("day_time"),
                        rs.getString("capacity"),
                        rs.getString("semester"),
                        rs.getInt("year")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching sections: " + ex.getMessage());
        }
    }

    private void clearAll() {
        sectionIdField.setText("");
        courseIdField.setSelectedIndex(-1);
        instructorIdField.setSelectedIndex(-1);
        dayTimeField.setText("");
        capacityField.setText("");
        semesterField.setText("");
        yearField.setText("");
    }

    private void fetchCourseIds() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             ResultSet rs = conn.createStatement().executeQuery("SELECT course_id FROM courses")) {

            while (rs.next()) courseIdField.addItem(rs.getString("course_id"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading courses.");
        }
    }

    private void fetchInstructorIds() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             ResultSet rs = conn.createStatement().executeQuery("SELECT instructor_id FROM instructors")) {

            while (rs.next()) instructorIdField.addItem(rs.getString("instructor_id"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading instructors.");
        }
    }

    public static void main(String[] args) {
        new sections();
    }
}