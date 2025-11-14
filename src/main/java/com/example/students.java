package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class students extends JFrame {

    private JTextField studentIdField, rollNoField, programmeField, yearField, userIdField;
    private JButton addButton, updateButton, deleteButton, viewButton,clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser="";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public students() {

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Students Management                "+"Welcome "+loggedInUser);
        setSize(850, 450);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel -------------------
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        inputPanel.add(new JLabel("Student ID:"));
        studentIdField = new JTextField();
        inputPanel.add(studentIdField);

        inputPanel.add(new JLabel("Roll No:"));
        rollNoField = new JTextField();
        inputPanel.add(rollNoField);

        inputPanel.add(new JLabel("Programme:"));
        programmeField = new JTextField();
        inputPanel.add(programmeField);

        inputPanel.add(new JLabel("Year:"));
        yearField = new JTextField();
        inputPanel.add(yearField);


        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        viewButton = new JButton("View All");
        clearButton=new JButton("Reset");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(clearButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // ------------------- Table -------------------
        tableModel = new DefaultTableModel(new String[]{"Student ID", "Roll No", "Programme", "Year"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                int selectedRow=table.getSelectedRow();
                if(selectedRow!=-1){
                    String studentId=tableModel.getValueAt(selectedRow,0).toString();
                    String rollno=tableModel.getValueAt(selectedRow,1).toString();
                    String program=tableModel.getValueAt(selectedRow,2).toString();
                    String year=tableModel.getValueAt(selectedRow,3).toString();


                    studentIdField.setText(studentId);
                    rollNoField.setText(rollno);
                    programmeField.setText(program);
                    yearField.setText(year);
                }
            }
        });

        // ------------------- Actions -------------------
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        viewButton.addActionListener(e -> fetchStudents());
        clearButton.addActionListener(e -> clearAll());
        setVisible(true);
    }

    // ------------------- Add Student -------------------
    private void addStudent() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO students(student_id, role_no, programme, year, user_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentIdField.getText().trim());
            stmt.setInt(2, Integer.parseInt(rollNoField.getText().trim()));
            stmt.setString(3, programmeField.getText().trim());
            stmt.setInt(4, Integer.parseInt(yearField.getText().trim()));
            stmt.setString(5, loggedInUser.trim());
            stmt.executeUpdate();
            fetchStudents();
            JOptionPane.showMessageDialog(this, "Student added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage());
        }
    }

    // ------------------- Update Student -------------------
    private void updateStudent() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "UPDATE students SET role_no=?, programme=?, year=?, user_id=? WHERE student_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(rollNoField.getText().trim()));
            stmt.setString(2, programmeField.getText().trim());
            stmt.setInt(3, Integer.parseInt(yearField.getText().trim()));
            stmt.setString(4, loggedInUser.trim());
            stmt.setString(5, studentIdField.getText().trim());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No student found with ID: " + studentIdField.getText());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage());
        }
    }

    // ------------------- Delete Student -------------------
    private void deleteStudent() {
        String studentId = studentIdField.getText().trim();
        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Student ID to delete.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "DELETE FROM students WHERE student_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                fetchStudents();
            } else {
                JOptionPane.showMessageDialog(this, "No student found with ID: " + studentId);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage());
        }
    }

    // ------------------- View All Students -------------------
    private void fetchStudents() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {

            tableModel.setRowCount(0); // clear old data
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("student_id"),
                        rs.getInt("role_no"),
                        rs.getString("programme"),
                        rs.getInt("year"),
                        rs.getString("user_id")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching students: " + ex.getMessage());
        }
    }
    private void clearAll(){
        studentIdField.setText("");
        rollNoField.setText("");
        programmeField.setText("");
        yearField.setText("");

    }


//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(students::new);
//    }
}
