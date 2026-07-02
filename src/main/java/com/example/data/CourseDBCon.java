package com.example.data;
import com.example.domain.CourseGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class CourseDBCon {

    /**
     * Fetches all courses from the database.
     */
    public List<CourseGetSet> getAllCourses() throws SQLException {
        List<CourseGetSet> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses";


        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                CourseGetSet course = new CourseGetSet(
                        rs.getString("course_id"),
                        rs.getString("title"),
                        rs.getInt("credits")
                );
                courses.add(course);
            }
        }
        return courses;
    }

    /**
     * Adds a new course to the database.
     */
    public void addCourse(CourseGetSet course) throws SQLException {
        String sql = "INSERT INTO courses(course_id, title, credits) VALUES(?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, course.getCourseId());
            stmt.setString(2, course.getTitle());
            stmt.setInt(3, course.getCredits());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing course in the database.
     */
    public boolean updateCourse(CourseGetSet course) throws SQLException {
        String sql = "UPDATE courses SET title = ?, credits = ? WHERE course_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, course.getTitle());
            stmt.setInt(2, course.getCredits());
            stmt.setString(3, course.getCourseId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes a course from the database by its ID.
     */
    public boolean deleteCourse(String courseId) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, courseId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }


    /**
     * Fetches only the course IDs, ordered for dropdown lists.
     */
    public List<String> getAllCourseIds() throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT course_id FROM courses ORDER BY course_id";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString("course_id"));
            }
        }
        return ids;
    }
}