// Save as: com/example/ui/dashboard_instructor.java
package com.example.ui;

import com.example.UserSession;
import com.example.domain.GradeGetSet;
import com.example.domain.NotificationGetSet;
import com.example.domain.SectionGetSet;
import com.example.service.InstructorDashboardServ;
import com.example.service.NotificationHelpingServ; // Bonus: Notifications
import com.example.service.SettingHelpingServ;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class dashboard_instructor_Interface extends JFrame {

    private String instructorId; // from login (user_id)

    // Buttons
    private JButton mySectionsButton, myGradesButton, statsButton, manageGradesButton,
            changePasswordButton, notificationsButton, logoutButton;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel maintenanceBanner;

    // Services
    private InstructorDashboardServ service;
    private NotificationHelpingServ notificationService; // Bonus Service

    public dashboard_instructor_Interface(String instructorId) {
        this.instructorId = instructorId;
        this.service = new InstructorDashboardServ();
        this.notificationService = new NotificationHelpingServ(); // Initialize

        setTitle("Instructor Dashboard - University ERP");
        setSize(850, 550); // Slightly wider to fit buttons
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Header ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Welcome, Instructor " + instructorId, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerPanel.add(title, BorderLayout.CENTER);

        // ---------- Maintenance Banner ----------
        maintenanceBanner = new JLabel("MAINTENANCE MODE IS ON: Grade changes are disabled.", JLabel.CENTER);
        maintenanceBanner.setOpaque(true);
        maintenanceBanner.setBackground(Color.RED);
        maintenanceBanner.setForeground(Color.WHITE);
        maintenanceBanner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        maintenanceBanner.setVisible(false); // Hide by default
        headerPanel.add(maintenanceBanner, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // ---------- Table (Non-Editable) ----------
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Disable editing
            }
        };
        table = new JTable(tableModel);
        // Add sorting (Bonus)
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- Buttons ----------
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        mySectionsButton = new JButton("View My Sections");
        myGradesButton = new JButton("View My Students' Grades");
        statsButton = new JButton("View Grade Stats");

        manageGradesButton = new JButton("Manage/Enter Grades");
        manageGradesButton.setBackground(new Color(100, 150, 255)); // Highlight key action

        notificationsButton = new JButton("🔔 Notifications");
        changePasswordButton = new JButton("Change Password");
        logoutButton = new JButton("Logout");

        buttonPanel.add(mySectionsButton);
        buttonPanel.add(myGradesButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(manageGradesButton);
        buttonPanel.add(notificationsButton); // Added
        buttonPanel.add(changePasswordButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // ---------- Button Actions ----------
        mySectionsButton.addActionListener(e -> fetchMySections());
        myGradesButton.addActionListener(e -> fetchMyGrades());
        statsButton.addActionListener(e -> showStats());
        manageGradesButton.addActionListener(e -> openGradeManager());

        notificationsButton.addActionListener(e -> showNotifications()); // Added
        changePasswordButton.addActionListener(e -> new ChangePasswordDialog_Interface(this));
        logoutButton.addActionListener(e -> logout());

        // --- Initial Load ---
        checkMaintenance();
        fetchMySections(); // Show sections by default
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
            // manageGradesButton could be disabled here if you want strict blocking
        } catch (Exception ex) {
            maintenanceBanner.setText("Could not read settings. Changes may be disabled.");
            maintenanceBanner.setBackground(Color.ORANGE);
            maintenanceBanner.setVisible(true);
        }
    }

    // ---------- View My Sections ----------
    private void fetchMySections() {
        try {
            tableModel.setColumnIdentifiers(new String[]{
                    "Section ID", "Course ID", "Day-Time", "Capacity", "Semester", "Year"
            });
            tableModel.setRowCount(0);

            List<SectionGetSet> sections = service.getMySections(instructorId);
            for (SectionGetSet s : sections) {
                tableModel.addRow(new Object[]{
                        s.getSectionId(),
                        s.getCourseId(),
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

    // ---------- View My Grades (Read-Only) ----------
    private void fetchMyGrades() {
        try {
            tableModel.setColumnIdentifiers(new String[]{"Grade ID", "Enrollment ID", "Component", "Score", "Final Grade"});
            tableModel.setRowCount(0);

            List<GradeGetSet> grades = service.getMyGrades(instructorId);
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

    // ---------- Open Grade Manager (Dedicated Window) ----------
    private void openGradeManager() {
        new instructor_gradebook_Interface(this.instructorId);
    }

    // ---------- View Stats ----------
    private void showStats() {
        try {
            String statsMessage = service.getMyStats(instructorId);
            JOptionPane.showMessageDialog(this, statsMessage, "Class Statistics", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error calculating stats: " + ex.getMessage());
        }
    }

    // ---------- Show Notifications (Bonus) ----------
    private void showNotifications() {
        try {
            List<NotificationGetSet> list = notificationService.getMyNotifications(instructorId);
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