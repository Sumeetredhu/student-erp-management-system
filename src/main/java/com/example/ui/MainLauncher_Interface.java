//package com.example;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.ActionEvent;
//
//public class MainLauncher extends JFrame {
//
//    public MainLauncher() {
//        setTitle("University ERP System - Launcher");
//        setSize(600, 400);
//        setDefaultCloseOperation(EXIT_ON_CLOSE);
//        setLocationRelativeTo(null);
//        setLayout(new BorderLayout(10, 10));
//
//        // ---------- Header ----------
//        JLabel title = new JLabel("UNIVERSITY ERP SYSTEM", JLabel.CENTER);
//        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
//        title.setForeground(new Color(0, 70, 140));
//        add(title, BorderLayout.NORTH);
//
//        // ---------- Center Panel ----------
//        JPanel centerPanel = new JPanel(new BorderLayout());
//        JLabel logo = new JLabel("🎓", JLabel.CENTER);
//        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
//        centerPanel.add(logo, BorderLayout.CENTER);
//
//        JLabel subtitle = new JLabel("Manage Students, Courses, Instructors & Grades", JLabel.CENTER);
//        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
//        centerPanel.add(subtitle, BorderLayout.SOUTH);
//
//        add(centerPanel, BorderLayout.CENTER);
//
//        // ---------- Button Panel ----------
//        JPanel buttonPanel = new JPanel(new FlowLayout());
//        JButton launchButton = new JButton("Launch System");
//        JButton exitButton = new JButton("Exit");
//
//        launchButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
//        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
//
//        buttonPanel.add(launchButton);
//        buttonPanel.add(exitButton);
//        add(buttonPanel, BorderLayout.SOUTH);
//
//        // ---------- Button Actions ----------
//        launchButton.addActionListener((ActionEvent e) -> openLogin());
//        exitButton.addActionListener((ActionEvent e) -> System.exit(0));
//
//        setVisible(true);
//    }
//
//    // ---------- Open Login ----------
//    private void openLogin() {
//        dispose();
//        new login(); // Launch the login screen
//    }
//
////    public static void main(String[] args) {
////    }
//}




// Save as: com/example/ui/MainLauncher.java
// (This is your updated MainLauncher.java, moved to 'ui' package)
package com.example.ui; // Changed package

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainLauncher_Interface extends JFrame {

    public MainLauncher_Interface() {
        setTitle("University ERP System - Launcher");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Header ----------
        JLabel title = new JLabel("UNIVERSITY ERP SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(0, 70, 140));
        add(title, BorderLayout.NORTH);

        // ---------- Center Panel ----------
        JPanel centerPanel = new JPanel(new BorderLayout());
        JLabel logo = new JLabel("🎓", JLabel.CENTER); // Added emoji
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        centerPanel.add(logo, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Manage Students, Courses, Instructors & Grades", JLabel.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        centerPanel.add(subtitle, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // ---------- Button Panel ----------
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton launchButton = new JButton("Launch System");
        JButton exitButton = new JButton("Exit");

        launchButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));

        buttonPanel.add(launchButton);
        buttonPanel.add(exitButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // ---------- Button Actions ----------
        launchButton.addActionListener((ActionEvent e) -> openLogin());
        exitButton.addActionListener((ActionEvent e) -> System.exit(0));

        setVisible(true);
    }

    // ---------- Open Login ----------
    private void openLogin() {
        dispose();
        new login_Interface(); // Launch the login screen from the same 'ui' package
    }
}