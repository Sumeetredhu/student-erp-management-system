package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class dashboard_admin extends JFrame {

    private JButton coursesButton, studentsButton, instructorsButton, sectionsButton, enrollmentsButton, gradesButton, settingsButton, logoutButton;

    public dashboard_admin() {
        setTitle("Admin Dashboard - University ERP");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Header ----------
        String loggedInUser = UserSession.getInstance().getLoggedInUsername();
        JLabel title = new JLabel("Welcome "+loggedInUser, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // ---------- Button Panel ----------
        JPanel buttonPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        coursesButton = new JButton("Manage Courses");
        studentsButton = new JButton("Manage Students");
        instructorsButton = new JButton("Manage Instructors");
        sectionsButton = new JButton("Manage Sections");
        enrollmentsButton = new JButton("Manage Enrollments");
        gradesButton = new JButton("Manage Grades");
        settingsButton = new JButton("Maintenance Settings");
        logoutButton = new JButton("Logout");

        // Add buttons to panel
        buttonPanel.add(coursesButton);
        buttonPanel.add(studentsButton);
        buttonPanel.add(instructorsButton);
        buttonPanel.add(sectionsButton);
        buttonPanel.add(enrollmentsButton);
        buttonPanel.add(gradesButton);
        buttonPanel.add(settingsButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.CENTER);

        // ---------- Button Actions ----------
        coursesButton.addActionListener(e -> openWindow("courses"));
        studentsButton.addActionListener(e -> openWindow("students"));
        instructorsButton.addActionListener(e -> openWindow("instructors"));
        sectionsButton.addActionListener(e -> openWindow("sections"));
        enrollmentsButton.addActionListener(e -> openWindow("enrollments"));
        gradesButton.addActionListener(e -> openWindow("grades"));
        settingsButton.addActionListener(e -> openWindow("settings"));
        logoutButton.addActionListener(e -> logout());

        setVisible(true);
    }

    private void openWindow(String name) {
        try {
            switch (name) {
                case "courses":
                    new courses();
                    break;
                case "students":
                    new students();
                    break;
                case "instructors":
                    new instructors();
                    break;
                case "sections":
                    new sections();
                    break;
                case "enrollments":
                    new enrollments();
                    break;
                case "grades":
                    new grades();
                    break;
                case "settings":
                    new settings();
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Invalid module name!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error opening window: " + e.getMessage());
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new login(); // Return to login screen
        }
    }


}
