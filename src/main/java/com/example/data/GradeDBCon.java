package com.example.data;
import com.example.domain.StudentGradeEntryGetSet;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.ArrayList;
import com.example.domain.GradeGetSet;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class GradeDBCon {

    /**
     * Fetches all grades from the database.
     */
    public List<GradeGetSet> getAllGrades() throws SQLException {
        List<GradeGetSet> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                GradeGetSet g = new GradeGetSet(
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                );
                grades.add(g);
            }
        }
        return grades;
    }

    /**
     * Adds a new grade to the database.
     */
    public void addGrade(GradeGetSet grade) throws SQLException {
        String sql = "INSERT INTO grades(grade_id, enrollment_id, component, score, final_grade) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, grade.getGradeId());
            stmt.setString(2, grade.getEnrollmentId());
            stmt.setString(3, grade.getComponent());
            stmt.setInt(4, grade.getScore());
            stmt.setString(5, grade.getFinalGrade());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing grade in the database.
     */
    public boolean updateGrade(GradeGetSet grade) throws SQLException {
        String sql = "UPDATE grades SET enrollment_id=?, component=?, score=?, final_grade=? WHERE grade_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, grade.getEnrollmentId());
            stmt.setString(2, grade.getComponent());
            stmt.setInt(3, grade.getScore());
            stmt.setString(4, grade.getFinalGrade());
            stmt.setString(5, grade.getGradeId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes a grade from the database by its ID.
     */
    public boolean deleteGrade(String gradeId) throws SQLException {
        String sql = "DELETE FROM grades WHERE grade_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, gradeId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    /**
     * Calculates the average of all scores in the table.
     */
    public double getAverageScore() throws SQLException {
        String sql = "SELECT AVG(score) AS avg_score FROM grades";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("avg_score");
            }
        }
        return 0.0;
    }


    /**
     * Fetches all grade components for a specific student.
     */
    public List<GradeGetSet> getGradesByStudent(String studentId) throws SQLException {
        List<GradeGetSet> grades = new ArrayList<>();
        String sql = "SELECT g.* FROM grades g " +
                "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                "WHERE e.student_id = ?";
        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                grades.add(new GradeGetSet(
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                ));
            }
        }
        return grades;
    }

    /**
     * Fetches all grade components for all students in an instructor's sections.
     */
    public List<GradeGetSet> getGradesByInstructor(String instructorId) throws SQLException {
        List<GradeGetSet> grades = new ArrayList<>();
        String sql = "SELECT g.* FROM grades g " +
                "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "WHERE s.instructor_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, instructorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                grades.add(new GradeGetSet(
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                ));
            }
        }
        return grades;
    }

    public List<GradeGetSet> getGradesByEnrollment(String enrollmentId) throws SQLException {
        List<GradeGetSet> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE enrollment_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                grades.add(new GradeGetSet(
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                ));
            }
        }
        return grades;
    }

    public boolean upsertFinalGrade(String enrollmentId, int score, String letterGrade) throws SQLException {
        String sqlUpdate = "UPDATE grades SET score = ?, final_grade = ? WHERE enrollment_id = ? AND component = 'Final'";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {

            stmt.setInt(1, score);
            stmt.setString(2, letterGrade);
            stmt.setString(3, enrollmentId);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                return true;
            }
        }

        String sqlInsert = "INSERT INTO grades (grade_id, enrollment_id, component, score, final_grade) VALUES (?, ?, 'Final', ?, ?)";
        String newGradeId = "G_FINAL_" + enrollmentId;

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {

            stmt.setString(1, newGradeId);
            stmt.setString(2, enrollmentId);
            stmt.setInt(3, score);
            stmt.setString(4, letterGrade);

            stmt.executeUpdate();
            return true;
        }
    }


    /**
     * Fetches all grades for a specific section (by joining enrollments).
     */
    public List<GradeGetSet> getGradesBySection(String sectionId) throws SQLException {
        List<GradeGetSet> grades = new ArrayList<>();
        String sql = "SELECT g.* FROM grades g " +
                "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                "WHERE e.section_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                grades.add(new GradeGetSet(
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                ));
            }
        }
        return grades;
    }

    public List<StudentGradeEntryGetSet> getStudentGradesWithCourse(String studentId) throws SQLException {
        List<StudentGradeEntryGetSet> grades = new ArrayList<>();

        String sql = "SELECT c.course_id, g.component, g.score, g.final_grade " +
                "FROM grades g " +
                "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "WHERE e.student_id = ? " +
                "ORDER BY c.course_id, g.component";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                grades.add(new StudentGradeEntryGetSet(
                        rs.getString("course_id"),
                        rs.getString("component"),
                        rs.getInt("score"),
                        rs.getString("final_grade")
                ));
            }
        }
        return grades;
    }


}