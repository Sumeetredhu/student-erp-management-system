// Save as: com/example/ui/instructor_gradebook.java
package com.example.ui;

import com.example.service.GradeImportServ;
import java.io.File;
import com.example.domain.GradeGetSet;
import com.example.domain.SectionGetSet;
import com.example.domain.StudentGetSet;
import com.example.service.InstructorGradebookServ;
import com.example.service.MaintenanceModeException;
import com.example.service.SettingHelpingServ;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class instructor_gradebook_Interface extends JFrame {

    // Services
    private InstructorGradebookServ service;
    private GradeImportServ importService;
    private String instructorId;

    // UI Components
    private JComboBox<String> sectionComboBox;
    private JButton showStatsButton;
    private JButton importCsvButton;
    private JTable studentsTable;
    private JTable gradesTable;
    private DefaultTableModel studentsTableModel;
    private DefaultTableModel gradesTableModel;

    // Grade Entry Form
    private JTextField gradeIdField = new JTextField();
    private JTextField componentField = new JTextField();
    private JTextField scoreField = new JTextField();
    private JTextField finalGradeField = new JTextField();
    private JButton saveGradeButton;
    private JButton deleteGradeButton;
    private JButton clearGradeFormButton;
    private JLabel selectedStudentLabel;
    private JLabel maintenanceBanner;

    // Compute Final Grade Components
    private JTextField quizWeightField;
    private JTextField midtermWeightField;
    private JTextField endSemWeightField;
    private JButton computeFinalGradeButton;

    // Data Storage
    private List<SectionGetSet> mySections;
    private List<StudentGetSet> enrolledStudents;
    private String selectedEnrollmentId;

    public instructor_gradebook_Interface(String instructorId) {
        this.instructorId = instructorId;
        this.service = new InstructorGradebookServ();
        this.importService = new GradeImportServ();

        setTitle("Instructor Gradebook - " + instructorId);
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Top Panel ---
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectorPanel.add(new JLabel("My Sections:"));
        sectionComboBox = new JComboBox<>();
        sectionComboBox.setPreferredSize(new Dimension(300, 25));
        selectorPanel.add(sectionComboBox);

        showStatsButton = new JButton("Show Section Stats");
        showStatsButton.setEnabled(false);
        selectorPanel.add(showStatsButton);

        importCsvButton = new JButton("Import Grades (CSV)");
        importCsvButton.setEnabled(false);
        selectorPanel.add(importCsvButton);

        topPanel.add(selectorPanel, BorderLayout.CENTER);

        maintenanceBanner = new JLabel("MAINTENANCE MODE IS ON: Grade changes are disabled.", JLabel.CENTER);
        maintenanceBanner.setOpaque(true);
        maintenanceBanner.setBackground(Color.RED);
        maintenanceBanner.setForeground(Color.WHITE);
        maintenanceBanner.setVisible(false);
        topPanel.add(maintenanceBanner, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // --- Center Panel (Tables) ---
        JSplitPane centerPanel = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

        // Students Table
        JPanel studentsPanel = new JPanel(new BorderLayout());
        studentsPanel.setBorder(BorderFactory.createTitledBorder("Step 2: Select a Student"));
        studentsTableModel = new DefaultTableModel(new String[]{"Student ID", "Roll No", "Enrollment ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        studentsTable = new JTable(studentsTableModel);
        studentsPanel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);

        // Grades Table
        JPanel gradesPanel = new JPanel(new BorderLayout());
        gradesPanel.setBorder(BorderFactory.createTitledBorder("Step 3: Manage Grades for Selected Student"));
        selectedStudentLabel = new JLabel("Please select a student from the table above.");
        selectedStudentLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gradesPanel.add(selectedStudentLabel, BorderLayout.NORTH);

        gradesTableModel = new DefaultTableModel(new String[]{"Grade ID", "Component", "Score", "Final Grade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        gradesTable = new JTable(gradesTableModel);
        gradesPanel.add(new JScrollPane(gradesTable), BorderLayout.CENTER);

        centerPanel.setTopComponent(studentsPanel);
        centerPanel.setBottomComponent(gradesPanel);
        centerPanel.setResizeWeight(0.5);

        add(centerPanel, BorderLayout.CENTER);

        // --- Bottom Panel ---
        JSplitPane bottomSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        bottomSplitPane.setResizeWeight(0.6);

        // Panel 1: Grade Entry Form
        JPanel gradeEntryPanel = new JPanel(new BorderLayout(10, 10));
        gradeEntryPanel.setBorder(BorderFactory.createTitledBorder("Add / Edit Grade Component"));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.add(new JLabel("Component (e.g., quiz, midterm):"));
        componentField = new JTextField();
        formPanel.add(componentField);

        formPanel.add(new JLabel("Score:"));
        scoreField = new JTextField();
        formPanel.add(scoreField);

        formPanel.add(new JLabel("Final Grade (if component=Final):"));
        finalGradeField = new JTextField();
        formPanel.add(finalGradeField);

        gradeIdField.setEditable(false);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        saveGradeButton = new JButton("Save Component");
        deleteGradeButton = new JButton("Delete Component");
        clearGradeFormButton = new JButton("Clear Form");

        buttonPanel.add(saveGradeButton);
        buttonPanel.add(deleteGradeButton);
        buttonPanel.add(clearGradeFormButton);

        gradeEntryPanel.add(formPanel, BorderLayout.CENTER);
        gradeEntryPanel.add(buttonPanel, BorderLayout.SOUTH);
        bottomSplitPane.setLeftComponent(gradeEntryPanel);

        // Panel 2: Compute Final Grade
        JPanel computePanel = new JPanel(new BorderLayout(10, 10));
        computePanel.setBorder(BorderFactory.createTitledBorder("Compute Final Grade"));

        JPanel weightsPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        weightsPanel.add(new JLabel("Quiz Weight % (e.g., 20):"));
        quizWeightField = new JTextField("20");
        weightsPanel.add(quizWeightField);

        weightsPanel.add(new JLabel("Midterm Weight % (e.g., 30):"));
        midtermWeightField = new JTextField("30");
        weightsPanel.add(midtermWeightField);

        weightsPanel.add(new JLabel("End-sem Weight % (e.g., 50):"));
        endSemWeightField = new JTextField("50");
        weightsPanel.add(endSemWeightField);

        // --- FIXING THE BUTTON APPEARANCE ---
        computeFinalGradeButton = new JButton("Compute & Save Final Grade");
        computeFinalGradeButton.setBackground(new Color(0, 120, 0)); // Green
        computeFinalGradeButton.setForeground(Color.WHITE);
        computeFinalGradeButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        computeFinalGradeButton.setOpaque(true); // Fix for Mac
        computeFinalGradeButton.setBorderPainted(false); // Fix for Mac
        // ------------------------------------

        computePanel.add(new JLabel("Uses components named 'quiz', 'midterm', 'end-sem'"), BorderLayout.NORTH);
        computePanel.add(weightsPanel, BorderLayout.CENTER);
        computePanel.add(computeFinalGradeButton, BorderLayout.SOUTH);
        bottomSplitPane.setRightComponent(computePanel);

        add(bottomSplitPane, BorderLayout.SOUTH);

        // --- Action Listeners ---
        sectionComboBox.addActionListener(e -> onSectionSelected());
        showStatsButton.addActionListener(e -> showSectionStats());
        importCsvButton.addActionListener(e -> importCsv());

        studentsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onStudentSelected();
            }
        });

        gradesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onGradeSelected();
            }
        });

        saveGradeButton.addActionListener(e -> saveGrade());
        deleteGradeButton.addActionListener(e -> deleteGrade());
        clearGradeFormButton.addActionListener(e -> clearGradeForm());
        computeFinalGradeButton.addActionListener(e -> computeFinalGrade());

        // --- Initial Load ---
        checkMaintenance();
        loadSections();
        setVisible(true);
    }

    private void checkMaintenance() {
        try {
            SettingHelpingServ settingService = new SettingHelpingServ();
            boolean isMaintenance = settingService.isMaintenanceModeOn();
            maintenanceBanner.setVisible(isMaintenance);
            saveGradeButton.setEnabled(!isMaintenance);
            deleteGradeButton.setEnabled(!isMaintenance);
            computeFinalGradeButton.setEnabled(!isMaintenance);
            importCsvButton.setEnabled(!isMaintenance);
        } catch (Exception ex) {
            maintenanceBanner.setText("Could not read settings. Changes disabled.");
            maintenanceBanner.setBackground(Color.ORANGE);
            maintenanceBanner.setVisible(true);
            saveGradeButton.setEnabled(false);
            deleteGradeButton.setEnabled(false);
            computeFinalGradeButton.setEnabled(false);
            importCsvButton.setEnabled(false);
        }
    }

    private void loadSections() {
        try {
            mySections = service.getMySections(instructorId);
            sectionComboBox.removeAllItems();
            sectionComboBox.addItem("--- Select Your Section ---");
            for (SectionGetSet s : mySections) {
                sectionComboBox.addItem(s.getSectionId() + " (" + s.getCourseId() + ")");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading sections: " + ex.getMessage());
        }
    }

    private void onSectionSelected() {
        int selectedIndex = sectionComboBox.getSelectedIndex();
        if (selectedIndex <= 0) {
            studentsTableModel.setRowCount(0);
            gradesTableModel.setRowCount(0);
            selectedStudentLabel.setText("Please select a student.");
            showStatsButton.setEnabled(false);
            importCsvButton.setEnabled(false);
            return;
        }

        showStatsButton.setEnabled(true);
        importCsvButton.setEnabled(true);

        try {
            SectionGetSet selectedSection = mySections.get(selectedIndex - 1);
            enrolledStudents = service.getEnrolledStudents(selectedSection.getSectionId());
            studentsTableModel.setRowCount(0);

            for (StudentGetSet s : enrolledStudents) {
                String enrollmentId = s.getProgramme();
                studentsTableModel.addRow(new Object[]{s.getStudentId(), s.getRollNo(), enrollmentId});
            }

            gradesTableModel.setRowCount(0);
            selectedStudentLabel.setText("Please select a student.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void onStudentSelected() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow == -1) return;

        this.selectedEnrollmentId = studentsTableModel.getValueAt(selectedRow, 2).toString();
        String studentId = studentsTableModel.getValueAt(selectedRow, 0).toString();

        selectedStudentLabel.setText("Showing Grades for: " + studentId + " (Enrollment: " + selectedEnrollmentId + ")");

        try {
            List<GradeGetSet> grades = service.getGradesForStudent(selectedEnrollmentId);
            gradesTableModel.setRowCount(0);
            for (GradeGetSet g : grades) {
                gradesTableModel.addRow(new Object[]{g.getGradeId(), g.getComponent(), g.getScore(), g.getFinalGrade()});
            }
            clearGradeForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading grades: " + ex.getMessage());
        }
    }

    private void onGradeSelected() {
        int selectedRow = gradesTable.getSelectedRow();
        if (selectedRow == -1) return;

        gradeIdField.setText(gradesTableModel.getValueAt(selectedRow, 0).toString());
        componentField.setText(gradesTableModel.getValueAt(selectedRow, 1).toString());
        scoreField.setText(gradesTableModel.getValueAt(selectedRow, 2).toString());

        Object finalGradeObj = gradesTableModel.getValueAt(selectedRow, 3);
        finalGradeField.setText(finalGradeObj != null ? finalGradeObj.toString() : "");
    }

    private void saveGrade() {
        if (selectedEnrollmentId == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        try {
            String gradeId = gradeIdField.getText();
            String component = componentField.getText();
            int score = Integer.parseInt(scoreField.getText());
            String finalGrade = finalGradeField.getText();

            service.addOrUpdateGrade(gradeId, selectedEnrollmentId, component, score, finalGrade);

            JOptionPane.showMessageDialog(this, "Grade saved successfully.");
            onStudentSelected();

        } catch (MaintenanceModeException me) {
            JOptionPane.showMessageDialog(this, me.getMessage(), "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
            checkMaintenance();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Score must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving grade: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteGrade() {
        String gradeId = gradeIdField.getText();
        if (gradeId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a grade from the table to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this grade component?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.deleteGrade(gradeId);
            JOptionPane.showMessageDialog(this, "Grade deleted successfully.");
            onStudentSelected();

        } catch (MaintenanceModeException me) {
            JOptionPane.showMessageDialog(this, me.getMessage(), "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
            checkMaintenance();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting grade: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearGradeForm() {
        gradeIdField.setText("");
        componentField.setText("");
        scoreField.setText("");
        finalGradeField.setText("");
        gradesTable.clearSelection();
    }

    private void computeFinalGrade() {
        if (selectedEnrollmentId == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        try {
            int quizW = Integer.parseInt(quizWeightField.getText());
            int midtermW = Integer.parseInt(midtermWeightField.getText());
            int endSemW = Integer.parseInt(endSemWeightField.getText());

            String result = service.computeFinalGrade(selectedEnrollmentId, quizW, midtermW, endSemW);

            JOptionPane.showMessageDialog(this, "Final Grade Computed: " + result, "Success", JOptionPane.INFORMATION_MESSAGE);
            onStudentSelected();

        } catch (MaintenanceModeException me) {
            JOptionPane.showMessageDialog(this, me.getMessage(), "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
            checkMaintenance();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Weights must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error computing grade: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSectionStats() {
        int selectedIndex = sectionComboBox.getSelectedIndex();
        if (selectedIndex <= 0) return;

        try {
            String selectedItem = sectionComboBox.getSelectedItem().toString();
            String sectionId = selectedItem.split(" \\(")[0];

            String stats = service.getSectionStats(sectionId);
            JOptionPane.showMessageDialog(this, stats, "Class Statistics", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error calculating stats: " + ex.getMessage());
        }
    }

    private void importCsv() {
        int selectedIndex = sectionComboBox.getSelectedIndex();
        if (selectedIndex <= 0) return;

        String selectedItem = sectionComboBox.getSelectedItem().toString();
        String sectionId = selectedItem.split(" \\(")[0];

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Grade CSV File");
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String result = importService.importGradesFromCsv(file, sectionId);
                JOptionPane.showMessageDialog(this, result, "Import Result", JOptionPane.INFORMATION_MESSAGE);
                onSectionSelected();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error importing: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}