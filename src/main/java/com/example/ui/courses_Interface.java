package com.example.ui;

import com.example.UserSession;
import com.example.domain.CourseGetSet;
import com.example.service.CourseHelpingServ; // Import the service

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class courses_Interface extends JFrame {
    private JTextField courseIdField, titleField, creditsField;
    private JButton saveButton, updateButton, viewButton, deleteButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    // The UI only knows about the Service layer
    private CourseHelpingServ courseService;

    public courses_Interface() {
        // Initialize the service
        this.courseService = new CourseHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Course Management                " + "Welcome " + loggedInUser);
        setSize(850, 450);

        // IMPORTANT: Use DISPOSE_ON_CLOSE so it doesn't shut down the whole app
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // --------- Input Panel (Your code is fine) ------------
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Course Details"));
        inputPanel.add(new JLabel("Course ID:"));
        courseIdField = new JTextField();
        inputPanel.add(courseIdField);
        inputPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Credits:"));
        creditsField = new JTextField();
        inputPanel.add(creditsField);
        saveButton = new JButton("Save");
        updateButton = new JButton("Update");
        viewButton = new JButton("View All");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Reset");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        // --------- Table Panel (Your code is fine) ------------
        tableModel = new DefaultTableModel(new String[]{"Course ID", "Title", "Credits"}, 0) {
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
                    // Make text fields non-editable when a row is selected
                    // This prevents accidentally updating the Primary Key (Course ID)
                    courseIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    courseIdField.setEditable(false); // Lock the ID field

                    titleField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    creditsField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                }
            }
        });

        // --------- Button Actions (Refactored) ---------
        saveButton.addActionListener(e -> saveCourse());
        updateButton.addActionListener(e -> updateCourse());
        viewButton.addActionListener(e -> fetchCourses());
        deleteButton.addActionListener(e -> deleteCourse());
        clearButton.addActionListener(e -> clearAll());

        // Load data on start
        fetchCourses();
        setVisible(true);
    }

    /**
     * Calls the service to save a new course.
     */
    private void saveCourse() {
        try {
            String courseId = courseIdField.getText().trim();
            String title = titleField.getText().trim();
            int credits = Integer.parseInt(creditsField.getText().trim());

            // The UI calls the service, not the database
            courseService.addCourse(courseId, title, credits);

            JOptionPane.showMessageDialog(this, "Data saved successfully!");
            fetchCourses(); // Refresh table
            clearAll();     // Clear form

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Credits' must be a number.");
        } catch (Exception ex) {
            // This catches errors from the service (like "ID empty" or SQL errors)
            JOptionPane.showMessageDialog(this, "Error saving course: " + ex.getMessage());
        }
    }

    /**
     * Calls the service to update a selected course.
     */
    private void updateCourse() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to update.");
            return;
        }

        try {
            // ID is from the (non-editable) text field
            String courseId = courseIdField.getText().trim();
            String title = titleField.getText().trim();
            int credits = Integer.parseInt(creditsField.getText().trim());

            // Call the service
            boolean success = courseService.updateCourse(courseId, title, credits);

            if (success) {
                JOptionPane.showMessageDialog(this, "Data updated successfully!");
                fetchCourses();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with Course ID: " + courseId);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Credits' must be a number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating course: " + ex.getMessage());
        }
    }

    /**
     * Calls the service to delete a selected course.
     */
    private void deleteCourse() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.");
            return;
        }

        String courseId = courseIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete course " + courseId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Call the service
            boolean success = courseService.deleteCourse(courseId);

            if (success) {
                JOptionPane.showMessageDialog(this, "Course deleted successfully!");
                fetchCourses();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with Course ID: " + courseId);
            }
        } catch (Exception ex) {
            // Handle foreign key constraint errors (e.g., section exists)
            if (ex.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this, "Error: Cannot delete course. It is being used by a section.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting course: " + ex.getMessage());
            }
        }
    }

    /**
     * Calls the service to get all courses and fill the table.
     */
    private void fetchCourses() {
        try {
            tableModel.setRowCount(0); // Clear existing rows

            // Get data from the service
            List<CourseGetSet> courses = courseService.getAllCourses();

            // Populate the table
            for (CourseGetSet course : courses) {
                Object[] row = {
                        course.getCourseId(),
                        course.getTitle(),
                        course.getCredits()
                };
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching courses: " + ex.getMessage());
        }
    }

    /**
     * Clears the input fields and unlocks the ID field.
     */
    private void clearAll() {
        courseIdField.setText("");
        courseIdField.setEditable(true); // Re-enable for saving new courses
        titleField.setText("");
        creditsField.setText("");
        table.clearSelection();
    }
}
