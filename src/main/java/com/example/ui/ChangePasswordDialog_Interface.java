package com.example.ui;

import com.example.UserSession;
import com.example.service.UserAuthHelpingServ;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordDialog_Interface extends JDialog {

    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JButton changeButton;
    private JButton cancelButton;

    private UserAuthHelpingServ userAuthService;
    private String userId;

    public ChangePasswordDialog_Interface(JFrame parent) {
        super(parent, "Change Password", true); // true = modal (blocks other windows)
        this.userAuthService = new UserAuthHelpingServ();
        this.userId = UserSession.getInstance().getLoggedInUsername();

        setSize(400, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        inputPanel.add(new JLabel("Old Password:"));
        oldPasswordField = new JPasswordField();
        inputPanel.add(oldPasswordField);

        inputPanel.add(new JLabel("New Password:"));
        newPasswordField = new JPasswordField();
        inputPanel.add(newPasswordField);

        inputPanel.add(new JLabel("Confirm New Password:"));
        confirmPasswordField = new JPasswordField();
        inputPanel.add(confirmPasswordField);

        add(inputPanel, BorderLayout.CENTER);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        changeButton = new JButton("Change Password");
        cancelButton = new JButton("Cancel");

        buttonPanel.add(changeButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // --- Actions ---
        changeButton.addActionListener(e -> doChangePassword());
        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void doChangePassword() {
        String oldPass = new String(oldPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            userAuthService.changePassword(userId, oldPass, newPass);
            JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Close the dialog
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to change password: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}