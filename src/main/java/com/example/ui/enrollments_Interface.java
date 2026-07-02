package com.example.ui;

import com.example.UserSession;
import com.example.domain.EnrollmentGetSet;
import com.example.service.EnrollmentHelpingServ; // Import the service

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class enrollments_Interface extends JFrame {

    private JTextField enrollmentIdField, statusField;
    private JComboBox<String> studentIdField, sectionIdField;
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    // The UI only knows about the Service layer
    private EnrollmentHelpingServ enrollmentService;

    public enrollments_Interface() {
        this.enrollmentService = new EnrollmentHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Enrollments Management                " + "Welcome " + loggedInUser);
        setSize(850, 450);

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel -------------------
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Enrollment Details"));

        inputPanel.add(new JLabel("Enrollment ID:"));
        enrollmentIdField = new JTextField();
        inputPanel.add(enrollmentIdField);

        inputPanel.add(new JLabel("Student ID:"));
        studentIdField = new JComboBox<>(); // Now a JComboBox
        inputPanel.add(studentIdField);

        inputPanel.add(new JLabel("Section ID:"));
        sectionIdField = new JComboBox<>(); // Now a JComboBox
        inputPanel.add(sectionIdField);

        inputPanel.add(new JLabel("Status (Registered/Dropped):"));
        statusField = new JTextField("Registered"); // Default text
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
        tableModel = new DefaultTableModel(new String[]{"Enrollment ID", "Student ID", "Section ID", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    enrollmentIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    enrollmentIdField.setEditable(false); // Lock ID

                    studentIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 1).toString());
                    sectionIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
                    statusField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                }
            }
        });

        // ------------------- Actions (Refactored) -------------------
        addButton.addActionListener(e -> addEnrollment());
        updateButton.addActionListener(e -> updateEnrollment());
        deleteButton.addActionListener(e -> deleteEnrollment());
        viewButton.addActionListener(e -> fetchEnrollments());
        clearButton.addActionListener(e -> clearAll());

        // --- Load data on start ---
        loadDropdowns();
        fetchEnrollments();
        setVisible(true);
    }

    /**
     * Calls the service to fill the JComboBoxes.
     */
    private void loadDropdowns() {
        try {
            // Load Students
            studentIdField.removeAllItems();
            List<String> studentIds = enrollmentService.getStudentIdsForDropdown();
            for (String id : studentIds) {
                studentIdField.addItem(id);
            }

            // Load Sections
            sectionIdField.removeAllItems();
            List<String> sectionIds = enrollmentService.getSectionIdsForDropdown();
            for (String id : sectionIds) {
                sectionIdField.addItem(id);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students/sections: " + ex.getMessage());
        }
    }

    private void addEnrollment() {
        try {
            String enrollmentId = enrollmentIdField.getText().trim();
            String studentId = studentIdField.getSelectedItem().toString();
            String sectionId = sectionIdField.getSelectedItem().toString();
            String status = statusField.getText().trim();

            // Call the service, which has the capacity check logic
            enrollmentService.addEnrollment(enrollmentId, studentId, sectionId, status);

            JOptionPane.showMessageDialog(this, "Enrollment added successfully!");
            fetchEnrollments();
            clearAll();
        } catch (Exception ex) {
            // This will catch the "Section full" or "Duplicate entry" message
            JOptionPane.showMessageDialog(this, "Error adding enrollment: " + ex.getMessage());
        }
    }

    private void updateEnrollment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to update.");
            return;
        }

        try {
            String enrollmentId = enrollmentIdField.getText().trim();
            String studentId = studentIdField.getSelectedItem().toString();
            String sectionId = sectionIdField.getSelectedItem().toString();
            String status = statusField.getText().trim();

            boolean success = enrollmentService.updateEnrollment(enrollmentId, studentId, sectionId, status);

            if (success) {
                JOptionPane.showMessageDialog(this, "Enrollment updated successfully!");
                fetchEnrollments();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with this Enrollment ID.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating enrollment: " + ex.getMessage());
        }
    }

    private void deleteEnrollment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.");
            return;
        }

        String enrollmentId = enrollmentIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete enrollment " + enrollmentId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = enrollmentService.deleteEnrollment(enrollmentId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Enrollment deleted successfully!");
                fetchEnrollments();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + enrollmentId);
            }
        } catch (Exception ex) {
            if (ex.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this, "Error: Cannot delete enrollment. It has grades associated with it.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting enrollment: " + ex.getMessage());
            }
        }
    }

    private void fetchEnrollments() {
        try {
            tableModel.setRowCount(0);

            List<EnrollmentGetSet> enrollments = enrollmentService.getAllEnrollments();

            for (EnrollmentGetSet e : enrollments) {
                tableModel.addRow(new Object[]{
                        e.getEnrollmentId(),
                        e.getStudentId(),
                        e.getSectionId(),
                        e.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching enrollments: " + ex.getMessage());
        }
    }

    private void clearAll() {
        enrollmentIdField.setText("");
        enrollmentIdField.setEditable(true);
        studentIdField.setSelectedIndex(-1);
        sectionIdField.setSelectedIndex(-1);
        statusField.setText("Registered");
        table.clearSelection();
    }
}