//// Save as: com/example/data/ReportDao.java
//package com.example.data;
//
//import com.example.domain.TranscriptEntryGetSet;
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * DAO for generating complex reports like transcripts.
// */
//public class ReportDBCon {
//
//    /**
//     * Fetches all data needed for a student's transcript.
//     * This query joins courses, sections, enrollments, and grades.
//     */
//    public List<TranscriptEntryGetSet> getTranscriptData(String studentId) throws SQLException {
//        List<TranscriptEntryGetSet> transcript = new ArrayList<>();
//
//        // UPDATED SQL: Added all selected columns to the GROUP BY clause to satisfy strict SQL mode
//        String sql = "SELECT c.course_id, c.title, c.credits, s.semester, s.year, g.final_grade " +
//                "FROM enrollments e " +
//                "JOIN sections s ON e.section_id = s.section_id " +
//                "JOIN courses c ON s.course_id = c.course_id " +
//                "LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id " +
//                "WHERE e.student_id = ? AND (g.component = 'Final' OR g.component IS NULL) " +
//                "GROUP BY c.course_id, c.title, c.credits, s.semester, s.year, g.final_grade " +
//                "ORDER BY s.year, s.semester";
//
//        try (Connection conn = DbHelpingService.getErpConnection();
//             PreparedStatement stmt = conn.prepareStatement(sql)) {
//
//            stmt.setString(1, studentId);
//            ResultSet rs = stmt.executeQuery();
//
//            while (rs.next()) {
//                transcript.add(new TranscriptEntryGetSet(
//                        rs.getString("course_id"),
//                        rs.getString("title"),
//                        rs.getInt("credits"),
//                        rs.getString("final_grade"),
//                        rs.getString("semester"),
//                        rs.getInt("year")
//                ));
//            }
//        }
//        return transcript;
//    }
//

package com.example.data;

import com.example.domain.TranscriptEntryGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ReportDBCon {

    /**
     * Returns transcript data for a student in an easy, clean way.
     */
    public List<TranscriptEntryGetSet> getTranscriptData(String studentId) throws SQLException {

        List<TranscriptEntryGetSet> transcript = new ArrayList<>();

        String sql =
                "SELECT c.course_id, c.title, c.credits, " +
                        "       s.semester, s.year, g.final_grade " +
                        "FROM enrollments e " +
                        "JOIN sections s ON e.section_id = s.section_id " +
                        "JOIN courses c ON s.course_id = c.course_id " +
                        "LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id " +
                        "                     AND g.component = 'Final' " +
                        "WHERE e.student_id = ? " +
                        "ORDER BY s.year, s.semester";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transcript.add(new TranscriptEntryGetSet(
                        rs.getString("course_id"),
                        rs.getString("title"),
                        rs.getInt("credits"),
                        rs.getString("final_grade"),
                        rs.getString("semester"),
                        rs.getInt("year")
                ));
            }
        }

        return transcript;
    }
}