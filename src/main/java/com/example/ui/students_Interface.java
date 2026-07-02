package com.example.ui;

import com.example.UserSession;
import com.example.domain.StudentGetSet;
import com.example.service.StudentHelpingServ; // Import the service

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class students_Interface extends JFrame {

    private JTextField studentIdField, rollNoField, programmeField, yearField;
    // The userIdField is removed, as it should be the logged-in admin's ID
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    // The UI only knows about the Service layer
    private StudentHelpingServ studentService;

    public students_Interface() {
        this.studentService = new StudentHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Students Management                " + "Welcome " + loggedInUser);
        setSize(850, 450);

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel (Your code is fine) -------------------
        // Note: Removed the 6th row for user_id, as it's handled automatically
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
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
        clearButton = new JButton("Reset");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(clearButton);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // ------------------- Table (Your columns are fine) -------------------
        // Added 'user_id' to the table to see who added/updated them
        tableModel = new DefaultTableModel(new String[]{"Student ID", "Roll No", "Programme", "Year", "User ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    studentIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    studentIdField.setEditable(false); // Lock ID on select

                    rollNoField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    programmeField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    yearField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                }
            }
        });

        // ------------------- Actions (Refactored) -------------------
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        viewButton.addActionListener(e -> fetchStudents());
        clearButton.addActionListener(e -> clearAll());

        fetchStudents(); // Load on start
        setVisible(true);
    }

    /**
     * Calls the service to add a new student.
     */
    private void addStudent() {
        try {
            String studentId = studentIdField.getText().trim();
            int rollNo = Integer.parseInt(rollNoField.getText().trim());
            String programme = programmeField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());

            // Call the service, passing the logged-in admin's username
            studentService.addStudent(studentId, rollNo, programme, year, loggedInUser);

            JOptionPane.showMessageDialog(this, "Student added successfully!");
            fetchStudents();
            clearAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Roll No' and 'Year' must be numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage());
        }
    }

    /**
     * Calls the service to update a selected student.
     */
    private void updateStudent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to update.");
            return;
        }

        try {
            String studentId = studentIdField.getText().trim();
            int rollNo = Integer.parseInt(rollNoField.getText().trim());
            String programme = programmeField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());

            // Call the service
            boolean success = studentService.updateStudent(studentId, rollNo, programme, year, loggedInUser);

            if (success) {
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
                fetchStudents();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No student found with ID: " + studentId);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Roll No' and 'Year' must be numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage());
        }
    }

    /**
     * Calls the service to delete a selected student.
     */
    private void deleteStudent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.");
            return;
        }

        String studentId = studentIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student " + studentId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = studentService.deleteStudent(studentId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                fetchStudents();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No student found with ID: " + studentId);
            }
        } catch (Exception ex) {
            if (ex.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this, "Error: Cannot delete student. They are enrolled in a section.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage());
            }
        }
    }

    /**
     * Calls the service to get all students and fill the table.
     */
    private void fetchStudents() {
        try {
            tableModel.setRowCount(0); // clear old data

            // Get data from the service
            List<StudentGetSet> students = studentService.getAllStudents();

            for (StudentGetSet s : students) {
                tableModel.addRow(new Object[]{
                        s.getStudentId(),
                        s.getRollNo(),
                        s.getProgramme(),
                        s.getYear(),
                        s.getUserId()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching students: " + ex.getMessage());
        }
    }

    /**
     * Clears all input fields.
     */
    private void clearAll() {
        studentIdField.setText("");
        studentIdField.setEditable(true);
        rollNoField.setText("");
        programmeField.setText("");
        yearField.setText("");
        table.clearSelection();
    }
}