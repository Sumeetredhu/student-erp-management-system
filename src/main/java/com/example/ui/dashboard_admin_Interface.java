// Save as: com/example/ui/dashboard_admin.java
package com.example.ui;

import com.example.UserSession;
import com.example.service.BackupHelpingServ;
import com.example.service.NotificationHelpingServ; // Bonus: Notifications

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class dashboard_admin_Interface extends JFrame {

    // Buttons
    private JButton coursesButton, studentsButton, instructorsButton, sectionsButton,
            enrollmentsButton, gradesButton, settingsButton, usersButton,
            backupButton, restoreButton, changePasswordButton, notificationButton, logoutButton;

    // Services
    private BackupHelpingServ backupService;
    private NotificationHelpingServ notificationService;

    public dashboard_admin_Interface() {
        this.backupService = new BackupHelpingServ();
        this.notificationService = new NotificationHelpingServ();

        setTitle("Admin Dashboard - University ERP");
        setSize(750, 650); // Increased height for extra buttons
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Header ---
        String loggedInUser = UserSession.getInstance().getLoggedInUsername();
        JLabel title = new JLabel("Welcome Admin: " + loggedInUser, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // --- Button Panel (Grid) ---
        // Increased to 7 rows to fit Notification button
        JPanel buttonPanel = new JPanel(new GridLayout(7, 2, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // 1. Initialize Management Buttons
        coursesButton = new JButton("Manage Courses");
        studentsButton = new JButton("Manage Students");
        instructorsButton = new JButton("Manage Instructors");
        sectionsButton = new JButton("Manage Sections");
        enrollmentsButton = new JButton("Manage Enrollments");
        gradesButton = new JButton("Manage Grades");
        settingsButton = new JButton("Maintenance Settings");
        usersButton = new JButton("Manage Auth Users");

        // 2. Initialize Bonus Feature Buttons
        backupButton = new JButton("Backup Database");
        backupButton.setBackground(new Color(100, 150, 255)); // Blue-ish

        restoreButton = new JButton("Restore Database");
        restoreButton.setBackground(new Color(255, 100, 100)); // Red-ish

        notificationButton = new JButton("Send Notification");
        notificationButton.setBackground(new Color(255, 200, 0)); // Gold

        changePasswordButton = new JButton("Change Password");

        logoutButton = new JButton("Logout");

        // 3. Add Buttons to Panel (Order matters for the grid)
        buttonPanel.add(coursesButton);
        buttonPanel.add(studentsButton);
        buttonPanel.add(instructorsButton);
        buttonPanel.add(sectionsButton);
        buttonPanel.add(enrollmentsButton);
        buttonPanel.add(gradesButton);
        buttonPanel.add(settingsButton);
        buttonPanel.add(usersButton);

        buttonPanel.add(backupButton);
        buttonPanel.add(restoreButton);

        buttonPanel.add(notificationButton); // New Button
        buttonPanel.add(changePasswordButton);

        buttonPanel.add(logoutButton);
        // (Grid has 14 slots, we used 13. The last slot will be empty, which is fine)

        add(buttonPanel, BorderLayout.CENTER);

        // 4. Action Listeners
        coursesButton.addActionListener(e -> new courses_Interface());
        studentsButton.addActionListener(e -> new students_Interface());
        instructorsButton.addActionListener(e -> new instructors_Interface());
        sectionsButton.addActionListener(e -> new sections_Interface());
        enrollmentsButton.addActionListener(e -> new enrollments_Interface());
        gradesButton.addActionListener(e -> new grades_Interface());
        settingsButton.addActionListener(e -> new settings_Interface());
        usersButton.addActionListener(e -> new users_auth_page_Interface());

        // Bonus Actions
        backupButton.addActionListener(e -> doBackup());
        restoreButton.addActionListener(e -> doRestore());
        notificationButton.addActionListener(e -> sendNotification());
        changePasswordButton.addActionListener(e -> new ChangePasswordDialog_Interface(this));

        logoutButton.addActionListener(e -> logout());

        setVisible(true);
    }

    // --- Helper Methods ---

    private void doBackup() {
        try {
            String message = backupService.backupDatabase();
            JOptionPane.showMessageDialog(this, message, "Backup Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Backup failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doRestore() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select SQL Backup File");
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String message = backupService.restoreDatabase(file);
                JOptionPane.showMessageDialog(this, message, "Restore Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Restore failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void sendNotification() {
        String targetUser = JOptionPane.showInputDialog(this, "Enter User ID to notify (e.g., yash24630):");
        if (targetUser == null || targetUser.trim().isEmpty()) return;

        String message = JOptionPane.showInputDialog(this, "Enter Message:");
        if (message == null || message.trim().isEmpty()) return;

        try {
            notificationService.sendNotification(targetUser, message);
            JOptionPane.showMessageDialog(this, "Notification Sent!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UserSession.getInstance().clearSession();
            dispose();
            new login_Interface();
        }
    }
}