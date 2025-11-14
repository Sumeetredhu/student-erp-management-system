package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class courses extends JFrame {
    private JTextField courseIdField, titleField, creditsField;
    private JButton saveButton, updateButton, viewButton, deleteButton,clearButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private String loggedInUser="";

    private static final String URL = "jdbc:mysql://localhost:3306/Student?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "vasu@iiit2028";

    public courses() {

        loggedInUser = UserSession.getInstance().getLoggedInUsername();
        setTitle("Course Management                "+"Welcome "+loggedInUser);
        setSize(850, 450);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --------- Input Panel ------------
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Course Details"));

        inputPanel.add(new JLabel("Course ID:"));
        courseIdField = new JTextField();
        inputPanel.add(courseIdField);

        inputPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        inputPanel.add(titleField);

        inputPanel.add(new JLabel("Credits:"));
        creditsField = new JTextField();
        inputPanel.add(creditsField);

        saveButton = new JButton("Save");
        updateButton = new JButton("Update");
        viewButton = new JButton("View All");
        deleteButton = new JButton("Delete");
        clearButton=new JButton("Reset");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        inputPanel.add(buttonPanel);

        add(inputPanel, BorderLayout.NORTH);

        // --------- Table Panel ------------
        tableModel = new DefaultTableModel(new String[]{"Course ID", "Title", "Credits"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                int selectedRow=table.getSelectedRow();
                if(selectedRow!=-1){
                    String courseId=tableModel.getValueAt(selectedRow,0).toString();
                    String title=tableModel.getValueAt(selectedRow,1).toString();
                    String credits=tableModel.getValueAt(selectedRow,2).toString();
                    courseIdField.setText(courseId);
                    titleField.setText(title);
                    creditsField.setText(credits);
                }
            }
        });

        // --------- Button Actions ---------
        saveButton.addActionListener(e -> saveToDatabase(
                courseIdField.getText(),
                titleField.getText(),
                Integer.parseInt(creditsField.getText())
        ));

        updateButton.addActionListener(e -> {
            int selectedRow=table.getSelectedRow();
            if(selectedRow!=-1) {


                try {
                    updateToDatabase(
                            courseIdField.getText().trim(),
                            titleField.getText().trim(),
                            Integer.parseInt(creditsField.getText().trim())
                    );
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
                }
            }
            else{
                JOptionPane.showMessageDialog(this, "Select a row from table to Update " );
            }
        });

        viewButton.addActionListener(e -> fetchCourses());

        deleteButton.addActionListener(e -> {
            int selectedRow=table.getSelectedRow();
            if(selectedRow!=-1) {
                String id = courseIdField.getText().trim();
                if (!id.isEmpty()) {
                    deleteFromDatabase(id);
                } else {
                    JOptionPane.showMessageDialog(this, "Please enter a Course ID to delete");
                }
            }
            else{
                JOptionPane.showMessageDialog(this, "Select a row from table to Delete" );
            }

        });
        clearButton.addActionListener(e -> clearAll());


        setVisible(true);
    }

    private void saveToDatabase(String courseId, String title, int credits) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "INSERT INTO courses(course_id, title, credits) VALUES(?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, courseId);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data saved successfully!");
            fetchCourses();
            clearAll();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateToDatabase(String courseId, String title, int credits) {
        String sql = "UPDATE courses SET title = ?, credits = ? WHERE course_id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setInt(2, credits);
            stmt.setString(3, courseId);

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Data updated successfully!");
                fetchCourses();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with Course ID: " + courseId);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteFromDatabase(String courseId) {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, courseId);
            int rowsDeleted = stmt.executeUpdate();

            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Course deleted successfully!");
                fetchCourses();
                clearAll();
            } else {
                JOptionPane.showMessageDialog(this, "No record found with Course ID: " + courseId);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void fetchCourses() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM courses")) {

            tableModel.setRowCount(0); // Clear existing rows
            while (rs.next()) {
                Object[] row = {
                        rs.getString("course_id"),
                        rs.getString("title"),
                        rs.getInt("credits")
                };
                tableModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching courses: " + ex.getMessage());
        }
    }
    private void clearAll(){
        courseIdField.setText("");
        titleField.setText("");
        creditsField.setText("");
    }

//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(courses::new);
//    }
}
