package com.example;

import javax.swing.*;
import java.awt.*;

public class dashboard_instructor extends JFrame {

    private JButton mySectionsButton, gradesButton, statsButton, logoutButton;
    private String instructorId;  // from login (user_id)

    public dashboard_instructor(String instructorId) {
        this.instructorId = instructorId;

        setTitle("Instructor Dashboard - University ERP");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Header ----------
        JLabel title = new JLabel("Welcome, Instructor " + instructorId, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // ---------- Buttons ----------
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        mySectionsButton = new JButton("View My Sections");
        gradesButton = new JButton("Manage Grades");
        statsButton = new JButton("View Grade Stats");
        logoutButton = new JButton("Logout");

        buttonPanel.add(mySectionsButton);
        buttonPanel.add(gradesButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.CENTER);

        // ---------- Button Actions ----------
        mySectionsButton.addActionListener(e -> openMySections());
        gradesButton.addActionListener(e -> openGrades());
        statsButton.addActionListener(e -> showStats());
        logoutButton.addActionListener(e -> logout());

        setVisible(true);
    }

    // ---------- Open My Sections ----------
    private void openMySections() {
        JOptionPane.showMessageDialog(this,
                "This will show sections assigned to instructor: " + instructorId + "\nOpening sections module...");
        new sections(); // opens existing sections window (you already made it)
    }

    // ---------- Manage Grades ----------
    private void openGrades() {
        JOptionPane.showMessageDialog(this, "Opening grade management module...");
        new grades(); // reuse your grades module
    }

    // ---------- View Stats ----------
    private void showStats() {
        // This can be expanded to compute stats (average, distribution) from DB
        JOptionPane.showMessageDialog(this,
                "Feature: View overall grade statistics (average, pass%, etc.)\nYou can implement SQL AVG() and COUNT() queries later.");
    }

    // ---------- Logout ----------
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Logout now?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new login(); // return to login
        }
    }

//    public static void main(String[] args) {
//    }
}
