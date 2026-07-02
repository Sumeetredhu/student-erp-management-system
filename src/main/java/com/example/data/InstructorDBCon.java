package com.example.data;

import com.example.domain.InstructorGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class InstructorDBCon {

    /**
     * Fetches all instructors from the database.
     */
    public List<InstructorGetSet> getAllInstructors() throws SQLException {
        List<InstructorGetSet> instructors = new ArrayList<>();

        String sql = "SELECT instructor_id, instructor_name, department, date_joining, user_id FROM instructors";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InstructorGetSet instructor = new InstructorGetSet(
                        rs.getString("instructor_id"),
                        rs.getString("instructor_name"),
                        rs.getString("department"),
                        rs.getDate("date_joining"),
                        rs.getString("user_id")
                );
                instructors.add(instructor);
            }
        }
        return instructors;
    }

    /**
     * Adds a new instructor to the database.
     */
    public void addInstructor(InstructorGetSet instructor) throws SQLException {
        String sql = "INSERT INTO instructors(instructor_id, department, instructor_name, date_joining, user_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, instructor.getInstructorId());
            stmt.setString(2, instructor.getDepartment());
            stmt.setString(3, instructor.getName());
            // Convert java.util.Date to java.sql.Date for the PreparedStatement
            stmt.setDate(4, new java.sql.Date(instructor.getDateJoining().getTime()));
            stmt.setString(5, instructor.getUserId());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing instructor in the database.
     */
    public boolean updateInstructor(InstructorGetSet instructor) throws SQLException {
        String sql = "UPDATE instructors SET department=?, instructor_name=?, date_joining=?, user_id=? WHERE instructor_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, instructor.getDepartment());
            stmt.setString(2, instructor.getName());
            stmt.setDate(3, new java.sql.Date(instructor.getDateJoining().getTime()));
            stmt.setString(4, instructor.getUserId());
            stmt.setString(5, instructor.getInstructorId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes an instructor from the database by their ID.
     */
    public boolean deleteInstructor(String instructorId) throws SQLException {
        String sql = "DELETE FROM instructors WHERE instructor_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, instructorId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    /**
     * Fetches only the instructor IDs, ordered for dropdown lists.
     */
    public List<String> getAllInstructorIds() throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT instructor_id FROM instructors ORDER BY instructor_id";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString("instructor_id"));
            }
        }
        return ids;
    }
}