package com.example;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class dashboard_student extends JFrame {

    private String studentId; // received from login
    private JButton viewSectionsButton, registerButton, dropButton, myGradesButton, myEnrollmentsButton, logoutButton;
    private JTable table;
    private DefaultTableModel tableModel;

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public dashboard_student(String studentId) {
        this.studentId = studentId;

        setTitle("Student Dashboard - University ERP");
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Header ----------
        JLabel title = new JLabel("Welcome, Student " + studentId, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // ---------- Table ----------
        tableModel = new DefaultTableModel(new String[]{
                "Section ID", "Course ID", "Instructor ID", "Day-Time", "Capacity", "Semester", "Year"
        }, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- Buttons ----------
        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        viewSectionsButton = new JButton("View Available Sections");
        registerButton = new JButton("Register in Section");
        dropButton = new JButton("Drop Section");
        myGradesButton = new JButton("View My Grades");
        myEnrollmentsButton = new JButton("My Enrollments");
        logoutButton = new JButton("Logout");

        buttonPanel.add(viewSectionsButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(dropButton);
        buttonPanel.add(myEnrollmentsButton);
        buttonPanel.add(myGradesButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // ---------- Button Actions ----------
        viewSectionsButton.addActionListener(e -> fetchAvailableSections());
        registerButton.addActionListener(e -> registerForSection());
        dropButton.addActionListener(e -> dropSection());
        myEnrollmentsButton.addActionListener(e -> fetchMyEnrollments());
        myGradesButton.addActionListener(e -> fetchMyGrades());
        logoutButton.addActionListener(e -> logout());

        setVisible(true);
    }

    // ---------- View All Sections ----------
    private void fetchAvailableSections() {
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

    // ---------- Register in a Section ----------
    private void registerForSection() {
        String sectionId = JOptionPane.showInputDialog(this, "Enter Section ID to register:");
        if (sectionId == null || sectionId.isEmpty()) return;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Check capacity
            String countQuery = "SELECT COUNT(*) AS cnt FROM enrollments WHERE section_id=?";
            PreparedStatement countStmt = conn.prepareStatement(countQuery);
            countStmt.setString(1, sectionId);
            ResultSet countRs = countStmt.executeQuery();
            countRs.next();
            int currentCount = countRs.getInt("cnt");

            String capacityQuery = "SELECT capacity FROM sections WHERE section_id=?";
            PreparedStatement capStmt = conn.prepareStatement(capacityQuery);
            capStmt.setString(1, sectionId);
            ResultSet capRs = capStmt.executeQuery();

            int capacity = 0;
            if (capRs.next()) capacity = Integer.parseInt(capRs.getString("capacity"));

            if (currentCount >= capacity) {
                JOptionPane.showMessageDialog(this, "Section is full!");
                return;
            }

            // Insert new enrollment
            String insert = "INSERT INTO enrollments(enrollment_id, student_id, section_id, status) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(insert);
            String enrollId = "ENR" + System.currentTimeMillis(); // unique ID
            stmt.setString(1, enrollId);
            stmt.setString(2, studentId);
            stmt.setString(3, sectionId);
            stmt.setString(4, "Registered");
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registered successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error registering: " + ex.getMessage());
        }
    }

    // ---------- Drop Section ----------
    private void dropSection() {
        String sectionId = JOptionPane.showInputDialog(this, "Enter Section ID to drop:");
        if (sectionId == null || sectionId.isEmpty()) return;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM enrollments WHERE student_id=? AND section_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            stmt.setString(2, sectionId);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Section dropped successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No enrollment found for that section.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error dropping section: " + ex.getMessage());
        }
    }

    // ---------- View My Enrollments ----------
    private void fetchMyEnrollments() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT sections.*,enrollments.* FROM enrollments,sections WHERE enrollments.section_id=sections.section_id and student_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("section_id"),
                        rs.getString("course_id"),
                        rs.getString("instructor_id"),
                        "Status: " + rs.getString("status"),
                        "",
                        "",
                        ""
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching enrollments: " + ex.getMessage());
        }
    }

    // ---------- View My Grades ----------
    private void fetchMyGrades() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT g.grade_id, g.enrollment_id, g.component, g.score, g.final_grade " +
                    "FROM grades g JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                    "WHERE e.student_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            tableModel.setColumnIdentifiers(new String[]{"Grade ID", "Enrollment ID", "Component", "Score", "Final Grade"});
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

    // ---------- Logout ----------
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Logout now?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new login(); // return to login window
        }
    }

//    public static void main(String[] args) {
//         // for testing
//    }
}
