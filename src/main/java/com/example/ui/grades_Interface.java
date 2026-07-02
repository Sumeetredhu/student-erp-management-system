package com.example.ui;

import com.example.UserSession;
import com.example.domain.GradeGetSet;
import com.example.service.GradeHelpingServ; // Import the service

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class grades_Interface extends JFrame {

    private JTextField gradeIdField, componentField, scoreField, finalGradeField;
    private JComboBox<String> enrollmentIdField;
    private JButton addButton, updateButton, deleteButton, viewButton, avgButton, clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser = "";

    // The UI only knows about the Service layer
    private GradeHelpingServ gradeService;

    public grades_Interface() {
        this.gradeService = new GradeHelpingServ();

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Grades Management                " + "Welcome " + loggedInUser);
        setSize(850, 450);

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));


        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Grade Details"));

        inputPanel.add(new JLabel("Grade ID:"));
        gradeIdField = new JTextField();
        inputPanel.add(gradeIdField);

        inputPanel.add(new JLabel("Enrollment ID:"));
        enrollmentIdField = new JComboBox<>();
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

        tableModel = new DefaultTableModel(new String[]{"Grade ID", "Enrollment ID", "Component", "Score", "Final Grade"}, 0) {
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
                    gradeIdField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    gradeIdField.setEditable(false); // Lock ID

                    enrollmentIdField.setSelectedItem(tableModel.getValueAt(selectedRow, 1).toString());
                    componentField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    scoreField.setText(tableModel.getValueAt(selectedRow, 3).toString());

                    // Handle potential null value for final_grade
                    Object finalGradeObj = tableModel.getValueAt(selectedRow, 4);
                    finalGradeField.setText(finalGradeObj != null ? finalGradeObj.toString() : "");
                }
            }
        });

        // ------------------- Actions (Refactored) -------------------
        addButton.addActionListener(e -> addGrade());
        updateButton.addActionListener(e -> updateGrade());
        deleteButton.addActionListener(e -> deleteGrade());
        viewButton.addActionListener(e -> fetchGrades());
        avgButton.addActionListener(e -> showAverage());
        clearButton.addActionListener(e -> clearAll());

        // --- Load data on start ---
        loadEnrollmentIds();
        fetchGrades();
        setVisible(true);
    }

    /**
     * Calls the service to fill the JComboBox.
     */
    private void loadEnrollmentIds() {
        try {
            enrollmentIdField.removeAllItems();
            List<String> enrollmentIds = gradeService.getEnrollmentIdsForDropdown();
            for (String id : enrollmentIds) {
                enrollmentIdField.addItem(id);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading Enrollment IDs: " + ex.getMessage());
        }
    }

    private void addGrade() {
        try {
            String gradeId = gradeIdField.getText().trim();
            String enrollmentId = enrollmentIdField.getSelectedItem().toString();
            String component = componentField.getText().trim();
            int score = Integer.parseInt(scoreField.getText().trim());
            String finalGrade = finalGradeField.getText().trim();

            // Call the service
            gradeService.addGrade(gradeId, enrollmentId, component, score, finalGrade);

            JOptionPane.showMessageDialog(this, "Grade added successfully!");
            fetchGrades();
            clearAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Score' must be a valid number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding grade: " + ex.getMessage());
        }
    }

    private void updateGrade() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to update.");
            return;
        }

        try {
            String gradeId = gradeIdField.getText().trim();
            String enrollmentId = enrollmentIdField.getSelectedItem().toString();
            String component = componentField.getText().trim();
            int score = Integer.parseInt(scoreField.getText().trim());
            String finalGrade = finalGradeField.getText().trim();

            // Call the service
            boolean success = gradeService.updateGrade(gradeId, enrollmentId, component, score, finalGrade);

            if (success) {
                JOptionPane.showMessageDialog(this, "Grade updated successfully!");
                fetchGrades();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + gradeId);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: 'Score' must be a valid number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating grade: " + ex.getMessage());
        }
    }

    private void deleteGrade() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.");
            return;
        }

        String gradeId = gradeIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete grade " + gradeId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = gradeService.deleteGrade(gradeId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Grade deleted successfully!");
                fetchGrades();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + gradeId);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting grade: " + ex.getMessage());
        }
    }

    private void fetchGrades() {
        try {
            tableModel.setRowCount(0);

            List<GradeGetSet> grades = gradeService.getAllGrades();

            for (GradeGetSet g : grades) {
                tableModel.addRow(new Object[]{
                        g.getGradeId(),
                        g.getEnrollmentId(),
                        g.getComponent(),
                        g.getScore(),
                        g.getFinalGrade()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching grades: " + ex.getMessage());
        }
    }

    // ------------------- Show Average Score -------------------
    private void showAverage() {
        try {
            // Call the service
            double average = gradeService.getAverageScore();
            JOptionPane.showMessageDialog(this, "Overall Average Score: " + String.format("%.2f", average));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error calculating average: " + ex.getMessage());
        }
    }

    private void clearAll() {
        gradeIdField.setText("");
        gradeIdField.setEditable(true);
        enrollmentIdField.setSelectedIndex(-1);
        componentField.setText("");
        scoreField.setText("");
        finalGradeField.setText("");
        table.clearSelection();
    }
}