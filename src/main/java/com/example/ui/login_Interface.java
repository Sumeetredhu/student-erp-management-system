//package com.example;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.sql.*;
//
//
//// Shared user session class
//class UserSession {
//    private static UserSession instance;
//    private String loggedInUsername;
//
//    private UserSession() {} // Private constructor for singleton
//
//    public static UserSession getInstance() {
//        if (instance == null) {
//            instance = new UserSession();
//        }
//        return instance;
//    }
//
//    public void setLoggedInUsername(String username) {
//        this.loggedInUsername = username;
//    }
//
//    public String getLoggedInUsername() {
//        return loggedInUsername;
//    }
//}
//
//public class login extends JFrame {
//
//    private JTextField userIdField;
//    private JPasswordField passwordField;
//    private JButton loginButton, clearButton;
//    public String loginUser="";
//
//    private static final String URL = "jdbc:mysql://localhost:3306/Auth?useSSL=false&serverTimezone=UTC";
//    private static final String USER = "root";
//    private static final String PASSWORD = "vasu@iiit2028";
//
//    public login() {
//        setTitle("University ERP - Login");
//        setSize(400, 250);
//        setDefaultCloseOperation(EXIT_ON_CLOSE);
//        setLocationRelativeTo(null);
//        setLayout(new BorderLayout(10, 10));
//
//        // ----------------- Title -----------------
//        JLabel title = new JLabel("University ERP Login", JLabel.CENTER);
//        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
//        add(title, BorderLayout.NORTH);
//
//        // ----------------- Input Panel -----------------
//        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
//        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
//
//        inputPanel.add(new JLabel("Username:"));
//        userIdField = new JTextField();
//        inputPanel.add(userIdField);
//
//        inputPanel.add(new JLabel("Password:"));
//        passwordField = new JPasswordField();
//        inputPanel.add(passwordField);
//
//        add(inputPanel, BorderLayout.CENTER);
//
//        // ----------------- Buttons -----------------
//        JPanel buttonPanel = new JPanel();
//        loginButton = new JButton("Login");
//        clearButton = new JButton("Clear");
//        buttonPanel.add(loginButton);
//        buttonPanel.add(clearButton);
//        add(buttonPanel, BorderLayout.SOUTH);
//
//        // ----------------- Button Actions -----------------
//        loginButton.addActionListener(e -> authenticate());
//        clearButton.addActionListener(e -> {
//            userIdField.setText("");
//            passwordField.setText("");
//        });
//
//        setVisible(true);
//    }
//
//    // ----------------- Authentication Logic -----------------
//    private void authenticate() {
//        String userId = userIdField.getText().trim();
//        String temp_password = new String(passwordField.getPassword()).trim();
//        String password=PasswordUtil.hashPassword(temp_password);
//        if (userId.isEmpty() || password.isEmpty()) {
//            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
//            return;
//        }
//
//        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
//            String sql = "SELECT username, role, password_hash FROM users_auth WHERE user_id=? AND status='active'";
//            PreparedStatement stmt = conn.prepareStatement(sql);
//            stmt.setString(1, userId);
//            ResultSet rs = stmt.executeQuery();
//
//            if (rs.next()) {
//                String storedPassword = rs.getString("password_hash");
//                String role = rs.getString("role");
//                String userName = rs.getString("username");
//
//                // ⚠️ NOTE: For now, plain comparison; later replace with BCrypt
//                if (password.equals(storedPassword)) {
//                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome, " + role);
//                    UserSession.getInstance().setLoggedInUsername(userIdField.getText());
//                    redirectToDashboard(role, userId);
//                } else {
//                    JOptionPane.showMessageDialog(this, "Incorrect Password!");
//                }
//            } else {
//                JOptionPane.showMessageDialog(this, "User not found or inactive!");
//            }
//
//        } catch (SQLException ex) {
//            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
//        }
//    }
//
//    // ----------------- Role-Based Redirection -----------------
//    private void redirectToDashboard(String role, String userId) {
//        dispose(); // close login window
//
//        switch (role.toLowerCase()) {
//            case "admin":
//                JOptionPane.showMessageDialog(null, "Opening Admin Dashboard...");
//                new dashboard_admin(); // we’ll create this next
//                break;
//
//            case "instructor":
//                JOptionPane.showMessageDialog(null, "Opening Instructor Dashboard...");
//                new dashboard_instructor(userId);
//                break;
//
//            case "student":
//                JOptionPane.showMessageDialog(null, "Opening Student Dashboard...");
//                new dashboard_student(userId);
//                break;
//
//            default:
//                JOptionPane.showMessageDialog(null, "Unknown role detected: " + role);
//        }
//    }
//
////    public static void main(String[] args) {
////    }
//}



// Save as: com/example/ui/login.java
package com.example.ui;

import com.example.service.AuthHelpingServ;

import javax.swing.*;
import java.awt.*;

public class login_Interface extends JFrame {

    private JTextField userIdField;
    private JPasswordField passwordField;
    private JButton loginButton, clearButton;

    // The UI only knows about the Service layer
    private AuthHelpingServ authService;

    public login_Interface() {
        // Initialize the service
        this.authService = new AuthHelpingServ();

        setTitle("University ERP - Login");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ----------------- Title -----------------
        JLabel title = new JLabel("University ERP Login", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        // ----------------- Input Panel -----------------
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        inputPanel.add(new JLabel("Username (User ID):"));
        userIdField = new JTextField();
        inputPanel.add(userIdField);

        inputPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        inputPanel.add(passwordField);

        add(inputPanel, BorderLayout.CENTER);

        // ----------------- Buttons -----------------
        JPanel buttonPanel = new JPanel();
        loginButton = new JButton("Login");
        clearButton = new JButton("Clear");
        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // ----------------- Button Actions -----------------
        loginButton.addActionListener(e -> authenticate());
        clearButton.addActionListener(e -> {
            userIdField.setText("");
            passwordField.setText("");
        });

        setVisible(true);
    }

    // ----------------- Authentication Logic -----------------
    private void authenticate() {
        String userId = userIdField.getText().trim();
        String plainPassword = new String(passwordField.getPassword()).trim();

        if (userId.isEmpty() || plainPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        // Call the service "brain" to handle authentication
        AuthHelpingServ.LoginResult result = authService.authenticate(userId, plainPassword);

        // Handle the clean result from the service
        switch (result) {
            case SUCCESS:
                JOptionPane.showMessageDialog(this, "Login Successful!");
                // UserSession is already set by the service
                redirectToDashboard(authService.getRole(), authService.getUserId());
                break;
            case INVALID_PASSWORD:
                JOptionPane.showMessageDialog(this, "Incorrect password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                break;
            case USER_NOT_FOUND:
                JOptionPane.showMessageDialog(this, "User not found.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                break;
            case ACCOUNT_INACTIVE:
                JOptionPane.showMessageDialog(this, "This account is inactive.", "Login Failed", JOptionPane.WARNING_MESSAGE);
                break;
            case DB_ERROR:
                JOptionPane.showMessageDialog(this, "A database error occurred. Please contact support.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
        }
    }

    // ----------------- Role-Based Redirection -----------------
    private void redirectToDashboard(String role, String userId) {
        dispose(); // close login window

        switch (role.toLowerCase()) {
            case "admin":
                new dashboard_admin_Interface();
                break;
            case "instructor":
                new dashboard_instructor_Interface(userId);
                break;
            case "student":
                new dashboard_student_Interface(userId);
                break;
            default:
                JOptionPane.showMessageDialog(null, "Unknown role detected: " + role);
                new login_Interface(); // Go back to login
        }
    }
}
