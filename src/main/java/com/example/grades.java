package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class grades extends JFrame {

    private JTextField gradeIdField, componentField, scoreField, finalGradeField;
    private JComboBox<String> enrollmentIdField;
    private JButton addButton, updateButton, deleteButton, viewButton, avgButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser="";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public grades() {

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Grades Management                "+"Welcome "+loggedInUser);
        setSize(850, 450);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));


        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Grade Details"));

        inputPanel.add(new JLabel("Grade ID:"));
        gradeIdField = new JTextField();
        inputPanel.add(gradeIdField);

        inputPanel.add(new JLabel("Enrollment ID:"));
        enrollmentIdField = new JComboBox<>();
        loadEnrollmentIds(); // Load IDs from DB
        inputPanel.add(enrollmentIdField);

        inputPanel.add(new JLabel("Component (Quiz/Midterm/Endsem):"));
        componentField = new JTextField();
        inputPanel.add(componentField);

        inputPanel.add(new JLabel("Score:"));
        scoreField = new JTextField();
        inputPanel.add(scoreField);

        inputPanel.add(new JLabel("Final Grade (A+/A/B/C...):"));
        finalGradeField = new JTextField();
        inputPanel.add(finalGradeField);

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        viewButton = new JButton("View All");
        avgButton = new JButton("Show Average (Score)");
        clearButton = new JButton("Reset");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(avgButton);
        buttonPanel.add(clearButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Grade ID", "Enrollment ID", "Component", "Score", "Final Grade"},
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
                    gradeIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    enrollmentIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 1).toString());
                    componentField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    scoreField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    finalGradeField.setText(tableModel.getValueAt(selectedRow, 4).toString());
                }
            }
        });


        addButton.addActionListener(e -> addGrade());
        updateButton.addActionListener(e -> updateGrade());
        deleteButton.addActionListener(e -> deleteGrade());
        viewButton.addActionListener(e -> fetchGrades());
        avgButton.addActionListener(e -> showAverage());
        clearButton.addActionListener(e -> clearAll());

        setVisible(true);
    }


    private void loadEnrollmentIds() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT enrollment_id FROM enrollments")) {

            enrollmentIdField.removeAllItems();
            while (rs.next()) {
                enrollmentIdField.addItem(rs.getString("enrollment_id"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading Enrollment IDs: " + ex.getMessage());
        }
    }

    private void addGrade() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO grades(grade_id, enrollment_id, component, score, final_grade) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, gradeIdField.getText().trim());
            stmt.setString(2, enrollmentIdField.getSelectedItem().toString());
            stmt.setString(3, componentField.getText().trim());
            stmt.setInt(4, Integer.parseInt(scoreField.getText().trim()));
            stmt.setString(5, finalGradeField.getText().trim());
            stmt.executeUpdate();
            fetchGrades();
            JOptionPane.showMessageDialog(this, "Grade added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding grade: " + ex.getMessage());
        }
    }


    private void updateGrade() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE grades SET enrollment_id=?, component=?, score=?, final_grade=? WHERE grade_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, enrollmentIdField.getSelectedItem().toString());
            stmt.setString(2, componentField.getText().trim());
            stmt.setInt(3, Integer.parseInt(scoreField.getText().trim()));
            stmt.setString(4, finalGradeField.getText().trim());
            stmt.setString(5, gradeIdField.getText().trim());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Grade updated successfully!");
                fetchGrades();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + gradeIdField.getText());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating grade: " + ex.getMessage());
        }
    }


    private void deleteGrade() {
        String id = gradeIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Grade ID to delete.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM grades WHERE grade_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, id);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Grade deleted successfully!");
                fetchGrades();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + id);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting grade: " + ex.getMessage());
        }
    }


    private void fetchGrades() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM grades")) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching grades: " + ex.getMessage());
        }
    }

    // ------------------- Show Average Score -------------------
    private void showAverage() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT AVG(score) AS avg_score FROM grades")) {

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Average Score: " + String.format("%.2f", rs.getDouble("avg_score")));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error calculating average: " + ex.getMessage());
        }
    }


    private void clearAll() {
        gradeIdField.setText("");
        enrollmentIdField.setSelectedIndex(-1);
        componentField.setText("");
        scoreField.setText("");
        finalGradeField.setText("");
    }

    // public static void main(String[] args) { }
}