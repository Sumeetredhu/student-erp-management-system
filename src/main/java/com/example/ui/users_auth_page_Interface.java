package com.example.ui;

import com.example.domain.UserAuthGetSet;
import com.example.service.UserAuthHelpingServ; // Import the service

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class users_auth_page_Interface extends JFrame {

    private JTextField userIdField, usernameField, roleField, statusField, lastLoginField;
    private JPasswordField passwordField;
    private JButton addButton, updateButton, deleteButton, viewButton, clearButton;

    private JTable table;
    private DefaultTableModel model;

    // The UI only knows about the Service layer
    private UserAuthHelpingServ userAuthService;

    public users_auth_page_Interface() {
        this.userAuthService = new UserAuthHelpingServ();

        setTitle("Users Management (Auth DB)");
        setSize(900, 500);

        // Use DISPOSE_ON_CLOSE
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel input = new JPanel(new GridLayout(7, 2, 8, 8));
        input.setBorder(BorderFactory.createTitledBorder("User Details"));

        input.add(new JLabel("User ID:"));
        userIdField = new JTextField();
        input.add(userIdField);

        input.add(new JLabel("Username:"));
        usernameField = new JTextField();
        input.add(usernameField);

        input.add(new JLabel("Role (student/instructor/admin):"));
        roleField = new JTextField();
        input.add(roleField);

        input.add(new JLabel("Password (for new users only):"));
        passwordField = new JPasswordField();
        input.add(passwordField);

        input.add(new JLabel("Status (active/inactive):"));
        statusField = new JTextField("active");
        input.add(statusField);

        input.add(new JLabel("Last Login (read-only):"));
        lastLoginField = new JTextField();
        lastLoginField.setEditable(false); // Last login should be set by the system
        input.add(lastLoginField);

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        viewButton = new JButton("View All");
        clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(clearButton);

        input.add(buttonPanel);
        add(input, BorderLayout.NORTH); // Changed from WEST to NORTH

        // Note: Variable name is 'model' in this file, not 'tableModel'
        model = new DefaultTableModel(new String[]{"User ID", "Username", "Role", "Status", "Last Login"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) return;

                userIdField.setText(model.getValueAt(row, 0).toString());
                userIdField.setEditable(false); // Lock ID

                usernameField.setText(model.getValueAt(row, 1).toString());
                roleField.setText(model.getValueAt(row, 2).toString());
                statusField.setText(model.getValueAt(row, 3).toString());

                Object lastLoginObj = model.getValueAt(row, 4);
                lastLoginField.setText(lastLoginObj != null ? lastLoginObj.toString() : "");

                passwordField.setText(""); // Clear password field on select
                passwordField.setEnabled(false); // Disable password field
            }
        });

        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        viewButton.addActionListener(e -> loadTable());
        clearButton.addActionListener(e -> clearFields());

        loadTable(); // Load on start
        setVisible(true);
    }

    private void addUser() {
        try {
            String userId = userIdField.getText().trim();
            String username = usernameField.getText().trim();
            String role = roleField.getText().trim();
            String plainPassword = new String(passwordField.getPassword()).trim();
            String status = statusField.getText().trim();

            // Call the service, which will hash the password
            userAuthService.addUser(userId, username, role, plainPassword, status);

            JOptionPane.showMessageDialog(this, "User added successfully!");
            loadTable();
            clearFields();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding user: " + ex.getMessage());
        }
    }

    private void updateUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table to update.");
            return;
        }

        try {
            String userId = userIdField.getText().trim();
            String username = usernameField.getText().trim();
            String role = roleField.getText().trim();
            String status = statusField.getText().trim();
            String lastLogin = lastLoginField.getText().trim();

            // Call the service. Note: We are NOT sending the password.
            boolean success = userAuthService.updateUser(userId, username, role, status, lastLogin);

            if (success) {
                JOptionPane.showMessageDialog(this, "User updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "User not found with ID: " + userId);
            }

            loadTable();
            clearFields();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating user: " + ex.getMessage());
        }
    }

    private void deleteUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table to delete.");
            return;
        }

        String userId = userIdField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete user " + userId + "?\n" +
                        "This may fail if they are linked to a student or instructor.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = userAuthService.deleteUser(userId);

            if (success) {
                JOptionPane.showMessageDialog(this, "User deleted!");
            } else {
                JOptionPane.showMessageDialog(this, "User not found with ID: " + userId);
            }

            loadTable();
            clearFields();

        } catch (Exception ex) {
            if (ex.getMessage().contains("foreign key constraint fails")) {
                JOptionPane.showMessageDialog(this, "Error: Cannot delete user. They are linked to a student or instructor in the ERP database.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + ex.getMessage());
            }
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        try {
            List<UserAuthGetSet> users = userAuthService.getAllUsers();

            for (UserAuthGetSet user : users) {
                model.addRow(new Object[]{
                        user.getUserId(),
                        user.getUsername(),
                        user.getRole(),
                        user.getStatus(),
                        user.getLastLogin()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + ex.getMessage());
        }
    }

    private void clearFields() {
        userIdField.setText("");
        userIdField.setEditable(true);
        usernameField.setText("");
        roleField.setText("");
        passwordField.setText("");
        passwordField.setEnabled(true); // Re-enable password field
        statusField.setText("active");
        lastLoginField.setText("");
        table.clearSelection();
    }
}