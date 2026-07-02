package com.example.data;

import com.example.domain.EnrollmentGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.example.domain.TimetableEntryGetSet;
import com.example.domain.StudentGetSet;
import java.util.ArrayList;
import java.util.List;


public class EnrollmentDBCon {

    /**
     * Gets the current number of students enrolled in a specific section.
     */
    public int getEnrollmentCountBySection(String sectionId) throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM enrollments WHERE section_id = ? AND status = 'Registered'";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            } else {
                return 0;
            }
        }
    }

    /**
     * Fetches all enrollments from the database.
     */
    public List<EnrollmentGetSet> getAllEnrollments() throws SQLException {
        List<EnrollmentGetSet> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                EnrollmentGetSet e = new EnrollmentGetSet(
                        rs.getString("enrollment_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getString("status")
                );
                enrollments.add(e);
            }
        }
        return enrollments;
    }

    /**
     * Adds a new enrollment to the database.
     */
    public void addEnrollment(EnrollmentGetSet enrollment) throws SQLException {
        String sql = "INSERT INTO enrollments(enrollment_id, student_id, section_id, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, enrollment.getEnrollmentId());
            stmt.setString(2, enrollment.getStudentId());
            stmt.setString(3, enrollment.getSectionId());
            stmt.setString(4, enrollment.getStatus());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing enrollment .
     */
    public boolean updateEnrollment(EnrollmentGetSet enrollment) throws SQLException {
        String sql = "UPDATE enrollments SET student_id=?, section_id=?, status=? WHERE enrollment_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, enrollment.getStudentId());
            stmt.setString(2, enrollment.getSectionId());
            stmt.setString(3, enrollment.getStatus());
            stmt.setString(4, enrollment.getEnrollmentId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes an enrollment from the database.
     */
    public boolean deleteEnrollment(String enrollmentId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE enrollment_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, enrollmentId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    /**
     * Fetches only the enrollment IDs, ordered for dropdown lists.
     */
    public List<String> getAllEnrollmentIds() throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT enrollment_id FROM enrollments ORDER BY enrollment_id";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString("enrollment_id"));
            }
        }
        return ids;
    }



    /**
     * Deletes an enrollment using the student and section IDs.
     * Used by the student dashboard for dropping courses.
     */
    public boolean deleteEnrollmentByStudentAndSection(String studentId, String sectionId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND section_id = ?";
        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, sectionId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    /**
     * Fetches all enrollments for a specific student.
     */
    public List<EnrollmentGetSet> getEnrollmentsByStudent(String studentId) throws SQLException {
        List<EnrollmentGetSet> enrollments = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, e.student_id, e.section_id, e.status, s.day_time, s.course_id " +
                "FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "WHERE e.student_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                EnrollmentGetSet e = new EnrollmentGetSet(
                        rs.getString("enrollment_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getString("status")
                );

                enrollments.add(e);
            }
        }
        return enrollments;
    }

    /**
     * Checks if a student is already enrolled in a specific section.
     */
    public boolean isStudentEnrolled(String studentId, String sectionId) throws SQLException {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND section_id = ?";
        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // True if a record exists
        }
    }





    /**
     * Fetches the complete timetable data for a specific student.
     * Joins enrollments, sections, courses, and instructors.
     */
    public List<TimetableEntryGetSet> getTimetableForStudent(String studentId) throws SQLException {
        List<TimetableEntryGetSet> timetable = new ArrayList<>();

        String sql = "SELECT c.course_id, c.title, e.section_id, s.day_time, i.instructor_name, e.status " +
                "FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "JOIN instructors i ON s.instructor_id = i.instructor_id " +
                "WHERE e.student_id = ? AND e.status = 'Registered'";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                timetable.add(new TimetableEntryGetSet(
                        rs.getString("course_id"),
                        rs.getString("title"),
                        rs.getString("section_id"),
                        rs.getString("day_time"),
                        rs.getString("instructor_name"),
                        rs.getString("status")
                ));
            }
        }
        return timetable;
    }


    public List<StudentGetSet> getEnrolledStudentsBySection(String sectionId) throws SQLException {
        List<StudentGetSet> students = new ArrayList<>();

        String sql = "SELECT DISTINCT s.*, e.enrollment_id " +
                "FROM students s " +
                "JOIN enrollments e ON s.student_id = e.student_id " +
                "WHERE e.section_id = ? AND e.status = 'Registered'";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                StudentGetSet student = new StudentGetSet(
                        rs.getString("student_id"),
                        rs.getInt("role_no"),
                        rs.getString("programme"),
                        rs.getInt("year"),
                        rs.getString("user_id")
                );
                student.setProgramme(rs.getString("enrollment_id"));
                students.add(student);
            }
        }
        return students;
    }


}