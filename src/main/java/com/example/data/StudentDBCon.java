package com.example.data;

import com.example.domain.StudentGetSet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class StudentDBCon {

    /**
     * Fetches all students from the database.
     */
    public List<StudentGetSet> getAllStudents() throws SQLException {
        List<StudentGetSet> students = new ArrayList<>();
        String sql = "SELECT student_id, role_no, programme, year, user_id FROM students";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                StudentGetSet student = new StudentGetSet(
                        rs.getString("student_id"),
                        rs.getInt("role_no"),
                        rs.getString("programme"),
                        rs.getInt("year"),
                        rs.getString("user_id")
                );
                students.add(student);
            }
        }
        return students;
    }

    /**
     * Adds a new student to the database.
     */
    public void addStudent(StudentGetSet student) throws SQLException {
        // Your SQL columns are 'role_no' and 'user_id'
        String sql = "INSERT INTO students(student_id, role_no, programme, year, user_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, student.getStudentId());
            stmt.setInt(2, student.getRollNo());
            stmt.setString(3, student.getProgramme());
            stmt.setInt(4, student.getYear());
            stmt.setString(5, student.getUserId());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing student in the database.
     */
    public boolean updateStudent(StudentGetSet student) throws SQLException {
        String sql = "UPDATE students SET role_no=?, programme=?, year=?, user_id=? WHERE student_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, student.getRollNo());
            stmt.setString(2, student.getProgramme());
            stmt.setInt(3, student.getYear());
            stmt.setString(4, student.getUserId());
            stmt.setString(5, student.getStudentId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes a student from the database by their ID.
     */
    public boolean deleteStudent(String studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    /**
     * Fetches only the section IDs, ordered for dropdown lists.
     */
    public List<String> getAllSectionIds() throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT section_id FROM sections ORDER BY section_id";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString("section_id"));
            }
        }
        return ids;
    }

    /**
     * Gets the capacity for a single section.
     */
    public int getSectionCapacity(String sectionId) throws SQLException {
        String sql = "SELECT capacity FROM sections WHERE section_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Integer.parseInt(rs.getString("capacity"));
            } else {
                return -1; // Not found
            }
        }
    }


    /**
     * Fetches only the student IDs, ordered for dropdown lists.
     */
    public List<String> getAllStudentIds() throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT student_id FROM students ORDER BY student_id";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString("student_id"));
            }
        }
        return ids;
    }
}