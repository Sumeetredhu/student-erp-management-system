// Save as: com/example/ui/sections.java
package com.example.ui;

import com.example.UserSession;
import com.example.domain.SectionGetSet;
import com.example.service.SectionHelpingServ; // Import the service
import java.util.Date; // Added for drop deadline
import java.util.Calendar; // Added for drop deadline
import java.text.SimpleDateFormat; // Added for drop deadline
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class sections_Interface extends JFrame {

    private JTextField sectionIdField, dayTimeField, capacityField, semesterField, yearField;
    private JComboBox<String> courseIdField, instructorIdField;
    private JSpinner deadlineSpinner; // Added for drop deadline
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";
    private SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // The UI only knows about the Service layer
    private SectionHelpingServ sectionService;

    public sections_Interface() {
        this.sectionService = new SectionHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Sections Management                " + "Welcome " + loggedInUser);
        setSize(850, 550); // Made it taller for the new field

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ------------------- Input Panel (Updated to 9 rows) -------------------
        JPanel inputPanel = new JPanel(new GridLayout(9, 2, 5, 5)); // Changed to 9 rows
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

        inputPanel.add(new JLabel("Day & Time (e.g., MWF 10-11):"));
        dayTimeField = new JTextField();
        inputPanel.add(dayTimeField);

        inputPanel.add(new JLabel("Capacity:"));
        capacityField = new JTextField();
        inputPanel.add(capacityField);

        inputPanel.add(new JLabel("Semester (e.g., Fall, Spring):"));
        semesterField = new JTextField();
        inputPanel.add(semesterField);

        inputPanel.add(new JLabel("Year (e.g., 2025):"));
        yearField = new JTextField();
        inputPanel.add(yearField);

        // --- New Drop Deadline Spinner ---
        inputPanel.add(new JLabel("Drop Deadline:"));
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        deadlineSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(deadlineSpinner, "yyyy-MM-dd");
        deadlineSpinner.setEditor(dateEditor);
        inputPanel.add(deadlineSpinner);
        // ---------------------------------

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

        // ------------------- Table (Updated columns) -------------------
        tableModel = new DefaultTableModel(
                new String[]{"Section ID", "Course ID", "Instructor ID", "Day & Time", "Capacity", "Semester", "Year", "Drop Deadline"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ------------------- Mouse Click (Updated) -------------------
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    sectionIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    sectionIdField.setEditable(false); // Lock ID

                    courseIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 1).toString());
                    instructorIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 2).toString());
                    dayTimeField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    capacityField.setText(tableModel.getValueAt(selectedRow, 4).toString());
                    semesterField.setText(tableModel.getValueAt(selectedRow, 5).toString());
                    yearField.setText(tableModel.getValueAt(selectedRow, 6).toString());

                    // Set the date spinner
                    try {
                        Object dateObj = tableModel.getValueAt(selectedRow, 7);
                        if (dateObj != null) {
                            Date date = sqlDateFormat.parse(dateObj.toString());
                            deadlineSpinner.setValue(date);
                        } else {
                            deadlineSpinner.setValue(new Date());
                        }
                    } catch (Exception ex) {
                        deadlineSpinner.setValue(new Date());
                    }
                }
            }
        });

        // ------------------- Actions (Refactored) -------------------
        addButton.addActionListener(e -> addSection());
        updateButton.addActionListener(e -> updateSection());
        deleteButton.addActionListener(e -> deleteSection());
        viewButton.addActionListener(e -> fetchSections());
        clearButton.addActionListener(e -> clearAll());

        // --- Load data on start ---
        loadDropdowns();
        fetchSections();
        setVisible(true);
    }

    /**
     * Calls the service to fill the JComboBoxes.
     */
    private void loadDropdowns() {
        try {
            // Load Courses
            courseIdField.removeAllItems();
            List<String> courseIds = sectionService.getCourseIdsForDropdown();
            for (String id : courseIds) {
                courseIdField.addItem(id);
            }

            // Load Instructors
            instructorIdField.removeAllItems();
            List<String> instructorIds = sectionService.getInstructorIdsForDropdown();
            for (String id : instructorIds) {
                instructorIdField.addItem(id);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading courses/instructors: " + ex.getMessage());
        }
    }

    /**
     * Updated to include dropDeadline
     */
    private void addSection() {
        try {
            // Get data from all fields
            String sectionId = sectionIdField.getText().trim();
            String courseId = courseIdField.getSelectedItem().toString();
            String instructorId = instructorIdField.getSelectedItem().toString();
            String dayTime = dayTimeField.getText().trim();
            int capacity = Integer.parseInt(capacityField.getText().trim());
            String semester = semesterField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            Date dropDeadline = (Date) deadlineSpinner.getValue(); // Get the date

            // Call the service with the new date
            sectionService.addSection(sectionId, courseId, instructorId, dayTime, capacity, semester, year, dropDeadline);

            JOptionPane.showMessageDialog(this, "Section added successfully!");
            fetchSections();
            clearAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Capacity' and 'Year' must be valid numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding section: " + ex.getMessage());
        }
    }

    /**
     * Updated to include dropDeadline
     */
    private void updateSection() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to update.");
            return;
        }

        try {
            String sectionId = sectionIdField.getText().trim();
            String courseId = courseIdField.getSelectedItem().toString();
            String instructorId = instructorIdField.getSelectedItem().toString();
            String dayTime = dayTimeField.getText().trim();
            int capacity = Integer.parseInt(capacityField.getText().trim());
            String semester = semesterField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            Date dropDeadline = (Date) deadlineSpinner.getValue(); // Get the date

            // Call the service with the new date
            boolean success = sectionService.updateSection(sectionId, courseId, instructorId, dayTime, capacity, semester, year, dropDeadline);

            if (success) {
                JOptionPane.showMessageDialog(this, "Section updated successfully!");
                fetchSections();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No section found with ID: " + sectionId);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Capacity' and 'Year' must be valid numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating section: " + ex.getMessage());
        }
    }

    private void deleteSection() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.");
            return;
        }

        String sectionId = sectionIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete section " + sectionId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = sectionService.deleteSection(sectionId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Section deleted successfully!");
                fetchSections();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + sectionId);
            }
        } catch (Exception ex) {
            if (ex.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this, "Error: Cannot delete section. Students are enrolled in it.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting section: " + ex.getMessage());
            }
        }
    }

    /**
     * Updated to show dropDeadline
     */
    private void fetchSections() {
        try {
            tableModel.setRowCount(0);

            // Get data from the service
            List<SectionGetSet> sections = sectionService.getAllSections();

            for (SectionGetSet s : sections) {
                tableModel.addRow(new Object[]{
                        s.getSectionId(),
                        s.getCourseId(),
                        s.getInstructorId(),
                        s.getDayTime(),
                        s.getCapacity(),
                        s.getSemester(),
                        s.getYear(),
                        // Add date to table, handling nulls
                        s.getDropDeadline() != null ? sqlDateFormat.format(s.getDropDeadline()) : null
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching sections: " + ex.getMessage());
        }
    }

    /**
     * Updated to reset deadlineSpinner
     */
    private void clearAll() {
        sectionIdField.setText("");
        sectionIdField.setEditable(true);
        courseIdField.setSelectedIndex(0);
        instructorIdField.setSelectedIndex(0);
        dayTimeField.setText("");
        capacityField.setText("");
        semesterField.setText("");
        yearField.setText("");
        deadlineSpinner.setValue(new Date()); // Reset the spinner
        table.clearSelection();
    }
}