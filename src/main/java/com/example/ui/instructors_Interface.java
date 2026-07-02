package com.example.ui;

import com.example.UserSession;
import com.example.domain.InstructorGetSet;
import com.example.service.InstructorHelpingServ; // Import the service

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class instructors_Interface extends JFrame {

    private JTextField instructorIdField, nameField, departmentField;
    private JSpinner dateSpinner; // Your date picker
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    // The UI only knows about the Service layer
    private InstructorHelpingServ instructorService;
    private SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public instructors_Interface() {
        this.instructorService = new InstructorHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Instructors Management                " + "Welcome " + loggedInUser);
        setSize(850, 450);

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel (Your code is fine) -------------------
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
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
        // Added User ID to the table
        tableModel = new DefaultTableModel(new String[]{"Instructor ID", "Name", "Department", "Date Joining", "User ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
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
                    instructorIdField.setEditable(false); // Lock ID

                    nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    departmentField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    try {
                        // Table stores date as a string, parse it back to a Date object
                        String dateStr = tableModel.getValueAt(selectedRow, 3).toString();
                        Date date = sqlDateFormat.parse(dateStr);
                        dateSpinner.setValue(date);
                    } catch (Exception ex) {
                        dateSpinner.setValue(new Date());
                    }
                }
            }
        });

        // ------------------- Actions (Refactored) -------------------
        addButton.addActionListener(e -> addInstructor());
        updateButton.addActionListener(e -> updateInstructor());
        deleteButton.addActionListener(e -> deleteInstructor());
        viewButton.addActionListener(e -> fetchInstructors());
        clearButton.addActionListener(e -> clearAll());

        fetchInstructors(); // Load on start
        setVisible(true);
    }

    // ------------------- Add Instructor -------------------
    private void addInstructor() {
        try {
            String instructorId = instructorIdField.getText().trim();
            String name = nameField.getText().trim();
            String department = departmentField.getText().trim();
            Date joiningDate = (Date) dateSpinner.getValue();

            // Call the service
            instructorService.addInstructor(instructorId, name, department, joiningDate, loggedInUser);

            JOptionPane.showMessageDialog(this, "Instructor added successfully!");
            fetchInstructors();
            clearAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding instructor: " + ex.getMessage());
        }
    }

    // ------------------- Update Instructor -------------------
    private void updateInstructor() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to update.");
            return;
        }

        try {
            String instructorId = instructorIdField.getText().trim();
            String name = nameField.getText().trim();
            String department = departmentField.getText().trim();
            Date joiningDate = (Date) dateSpinner.getValue();

            // Call the service
            boolean success = instructorService.updateInstructor(instructorId, name, department, joiningDate, loggedInUser);

            if (success) {
                JOptionPane.showMessageDialog(this, "Instructor updated successfully!");
                fetchInstructors();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No instructor found with ID: " + instructorId);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating instructor: " + ex.getMessage());
        }
    }

    // ------------------- Delete Instructor -------------------
    private void deleteInstructor() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.");
            return;
        }

        String instructorId = instructorIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete instructor " + instructorId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = instructorService.deleteInstructor(instructorId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Instructor deleted successfully!");
                fetchInstructors();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + instructorId);
            }
        } catch (Exception ex) {
            if (ex.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this, "Error: Cannot delete instructor. They are assigned to a section.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting instructor: " + ex.getMessage());
            }
        }
    }

    // ------------------- Fetch Instructors -------------------
    private void fetchInstructors() {
        try {
            tableModel.setRowCount(0);

            // Get data from the service
            List<InstructorGetSet> instructors = instructorService.getAllInstructors();

            for (InstructorGetSet i : instructors) {
                tableModel.addRow(new Object[]{
                        i.getInstructorId(),
                        i.getName(),
                        i.getDepartment(),
                        sqlDateFormat.format(i.getDateJoining()), // Format Date to String for the table
                        i.getUserId()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching instructors: " + ex.getMessage());
        }
    }

    private void clearAll() {
        instructorIdField.setText("");
        instructorIdField.setEditable(true);
        nameField.setText("");
        departmentField.setText("");
        dateSpinner.setValue(new Date()); // reset to today's date
        table.clearSelection();
    }
}