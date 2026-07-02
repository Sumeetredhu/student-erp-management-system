// Save as: com/example/ui/dashboard_student.java
package com.example.ui;

import com.example.UserSession;
import com.example.domain.NotificationGetSet;
import com.example.domain.SectionGetSet;
import com.example.domain.StudentGradeEntryGetSet;
import com.example.domain.TranscriptEntryGetSet;
import com.example.domain.TimetableEntryGetSet;
import com.example.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class dashboard_student_Interface extends JFrame {

    private String studentId; // received from login

    // Buttons
    private JButton viewSectionsButton, registerButton, dropButton, myGradesButton,
            myEnrollmentsButton, downloadTranscriptButton, changePasswordButton,
            notificationsButton, logoutButton;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel maintenanceBanner;

    // Services
    private StudentDashboardHelpingServ service;
    private ReportHelpingServ reportService;
    private NotificationHelpingServ notificationService;

    public dashboard_student_Interface(String studentId) {
        this.studentId = studentId;
        this.service = new StudentDashboardHelpingServ();
        this.reportService = new ReportHelpingServ();
        this.notificationService = new NotificationHelpingServ();

        setTitle("Student Dashboard - University ERP");
        setSize(950, 600); // Slightly wider/taller
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Header ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Welcome, Student " + studentId, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerPanel.add(title, BorderLayout.CENTER);

        // ---------- Maintenance Banner ----------
        maintenanceBanner = new JLabel("MAINTENANCE MODE IS ON: All changes are disabled.", JLabel.CENTER);
        maintenanceBanner.setOpaque(true);
        maintenanceBanner.setBackground(Color.RED);
        maintenanceBanner.setForeground(Color.WHITE);
        maintenanceBanner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        maintenanceBanner.setVisible(false); // Hide by default
        headerPanel.add(maintenanceBanner, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // ---------- Table ----------
        // Make table non-editable
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        // Add sorting capability (bonus feature)
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- Buttons (3x3 grid to fit everything) ----------
        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Initialize Buttons
        viewSectionsButton = new JButton("View Available Sections");
        registerButton = new JButton("Register in Section");
        dropButton = new JButton("Drop Section");

        myEnrollmentsButton = new JButton("My Enrollments/Timetable");
        myGradesButton = new JButton("View My Grades");
        downloadTranscriptButton = new JButton("Download Transcript (CSV)");

        notificationsButton = new JButton("🔔 Notifications");
        changePasswordButton = new JButton("Change Password");
        logoutButton = new JButton("Logout");

        // Add to panel
        buttonPanel.add(viewSectionsButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(dropButton);

        buttonPanel.add(myEnrollmentsButton);
        buttonPanel.add(myGradesButton);
        buttonPanel.add(downloadTranscriptButton);

        buttonPanel.add(notificationsButton);
        buttonPanel.add(changePasswordButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // ---------- Button Actions ----------
        viewSectionsButton.addActionListener(e -> fetchAvailableSections());
        registerButton.addActionListener(e -> registerForSection());
        dropButton.addActionListener(e -> dropSection());
        myEnrollmentsButton.addActionListener(e -> fetchMyEnrollments());
        myGradesButton.addActionListener(e -> fetchMyGrades());
        downloadTranscriptButton.addActionListener(e -> downloadTranscript());

        notificationsButton.addActionListener(e -> showNotifications());
        changePasswordButton.addActionListener(e -> new ChangePasswordDialog_Interface(this));
        logoutButton.addActionListener(e -> logout());

        // --- Initial Load ---
        checkMaintenance();
        fetchAvailableSections(); // Show catalog by default
        setVisible(true);
    }

    /**
     * Checks maintenance status and updates UI.
     */
    private void checkMaintenance() {
        try {
            SettingHelpingServ settingService = new SettingHelpingServ();
            boolean isMaintenance = settingService.isMaintenanceModeOn();

            maintenanceBanner.setVisible(isMaintenance);
            // Disable buttons if maintenance is on
            registerButton.setEnabled(!isMaintenance);
            dropButton.setEnabled(!isMaintenance);

        } catch (Exception ex) {
            maintenanceBanner.setText("Could not read settings. Changes disabled.");
            maintenanceBanner.setBackground(Color.ORANGE);
            maintenanceBanner.setVisible(true);
            registerButton.setEnabled(false);
            dropButton.setEnabled(false);
        }
    }

    // ---------- View All Sections ----------
    private void fetchAvailableSections() {
        try {
            tableModel.setColumnIdentifiers(new String[]{
                    "Section ID", "Course ID", "Instructor ID", "Day-Time", "Capacity", "Semester", "Year"
            });
            tableModel.setRowCount(0);

            List<SectionGetSet> sections = service.getAvailableSections();
            for (SectionGetSet s : sections) {
                tableModel.addRow(new Object[]{
                        s.getSectionId(),
                        s.getCourseId(),
                        s.getInstructorId(),
                        s.getDayTime(),
                        s.getCapacity(),
                        s.getSemester(),
                        s.getYear()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching sections: " + ex.getMessage());
        }
    }

    // ---------- Register in a Section ----------
    private void registerForSection() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a section from the 'View Available Sections' list first.");
            return;
        }
        String sectionId = tableModel.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Register for section " + sectionId + "?",
                "Confirm Registration",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.registerForSection(studentId, sectionId);
            JOptionPane.showMessageDialog(this, "Registered successfully in " + sectionId + "!");

        } catch (MaintenanceModeException me) {
            JOptionPane.showMessageDialog(this, me.getMessage(), "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
            checkMaintenance();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error registering: " + ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Drop Section ----------
    private void dropSection() {
        int selectedRow = table.getSelectedRow();

        // Check for 6 columns (Timetable view)
        if (selectedRow == -1 || tableModel.getColumnCount() != 6) {
            JOptionPane.showMessageDialog(this, "Please select a section from the 'My Enrollments/Timetable' list to drop.");
            return;
        }

        // Section ID is column 1 in the timetable view
        String sectionId = tableModel.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to drop section " + sectionId + "?",
                "Confirm Drop",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.dropSection(studentId, sectionId);
            JOptionPane.showMessageDialog(this, "Section " + sectionId + " dropped successfully!");
            fetchMyEnrollments();

        } catch (MaintenanceModeException me) {
            JOptionPane.showMessageDialog(this, me.getMessage(), "Maintenance Mode", JOptionPane.WARNING_MESSAGE);
            checkMaintenance();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error dropping section: " + ex.getMessage(), "Drop Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- View My Enrollments / Timetable ----------
    private void fetchMyEnrollments() {
        try {
            tableModel.setColumnIdentifiers(new String[]{
                    "Course ID", "Section ID", "Course Title", "Day/Time", "Instructor", "Status"
            });
            tableModel.setRowCount(0);

            List<TimetableEntryGetSet> timetable = service.getMyTimetable(studentId);

            for (TimetableEntryGetSet entry : timetable) {
                tableModel.addRow(new Object[]{
                        entry.getCourseId(),
                        entry.getSectionId(),
                        entry.getCourseTitle(),
                        entry.getDayTime(),
                        entry.getInstructorName(),
                        entry.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching timetable: " + ex.getMessage());
        }
    }

    // ---------- View My Grades ----------
    private void fetchMyGrades() {
        try {
            tableModel.setColumnIdentifiers(new String[]{
                    "Course ID", "Component", "Score", "Final Grade"
            });
            tableModel.setRowCount(0);

            List<StudentGradeEntryGetSet> grades = service.getMyGrades(studentId);

            for (StudentGradeEntryGetSet g : grades) {
                tableModel.addRow(new Object[]{
                        g.getCourseId(),
                        g.getComponent(),
                        g.getScore(),
                        g.getFinalGrade()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error fetching grades: " + ex.getMessage());
        }
    }

    // ---------- Download Transcript ----------
    private void downloadTranscript() {
        try {
            List<TranscriptEntryGetSet> transcript = reportService.getTranscript(studentId);

            if (transcript.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No completed courses found to generate a transcript.", "No Data", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Transcript");
            fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
            fileChooser.setSelectedFile(new File("Transcript_" + studentId + ".csv"));

            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                reportService.writeTranscriptToCsv(transcript, fileToSave);
                JOptionPane.showMessageDialog(this, "Transcript saved successfully to:\n" + fileToSave.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating transcript: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Show Notifications ----------
    private void showNotifications() {
        try {
            List<NotificationGetSet> list = notificationService.getMyNotifications(studentId);
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No new notifications.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (NotificationGetSet n : list) {
                sb.append("• ").append(n.toString()).append("\n\n");
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);

            JScrollPane scroll = new JScrollPane(textArea);
            scroll.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this, scroll, "My Notifications", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ---------- Logout ----------
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Logout now?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UserSession.getInstance().clearSession();
            dispose();
            new login_Interface();
        }
    }
}