package com.example.data;
import com.example.domain.SectionGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class SectionDBCon {

    /**
     * Fetches all sections from the database.
     */
    public List<SectionGetSet> getAllSections() throws SQLException {
        List<SectionGetSet> sections = new ArrayList<>();

        String sql = "SELECT section_id, course_id, instructor_id, day_time, capacity, semester, year, drop_deadline FROM sections";

        try (Connection conn = DbHelpingService.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SectionGetSet section = new SectionGetSet(
                        rs.getString("section_id"),
                        rs.getString("course_id"),
                        rs.getString("instructor_id"),
                        rs.getString("day_time"),
                        rs.getInt("capacity"), // Assumes capacity can be read as an int
                        rs.getString("semester"),
                        rs.getInt("year"),
                        rs.getDate("drop_deadline")
                );
                sections.add(section);
            }
        }
        return sections;
    }

    /**
     * Adds a new section to the database.
     */
    public void addSection(SectionGetSet section) throws SQLException {

        String sql = "INSERT INTO sections(section_id, course_id, instructor_id, day_time, capacity, semester, year, drop_deadline) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, section.getSectionId());
            stmt.setString(2, section.getCourseId());
            stmt.setString(3, section.getInstructorId());
            stmt.setString(4, section.getDayTime());
            stmt.setInt(5, section.getCapacity());
            stmt.setString(6, section.getSemester());
            stmt.setInt(7, section.getYear());


            stmt.setDate(8, new java.sql.Date(section.getDropDeadline().getTime()));

            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing section in the database.
     */
    public boolean updateSection(SectionGetSet section) throws SQLException {

        String sql = "UPDATE sections SET course_id=?, instructor_id=?, day_time=?, capacity=?, semester=?, year=?, drop_deadline=? WHERE section_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, section.getCourseId());
            stmt.setString(2, section.getInstructorId());
            stmt.setString(3, section.getDayTime());
            stmt.setInt(4, section.getCapacity());
            stmt.setString(5, section.getSemester());
            stmt.setInt(6, section.getYear());


            stmt.setDate(7, new java.sql.Date(section.getDropDeadline().getTime()));


            stmt.setString(8, section.getSectionId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes a section from the database by its ID.
     */
    public boolean deleteSection(String sectionId) throws SQLException {
        String sql = "DELETE FROM sections WHERE section_id=?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sectionId);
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
     * Returns -1 if section is not found.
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
                return -1;
            }
        }
    }

    /**
     * Fetches all sections assigned to a specific instructor.
     */
    public List<SectionGetSet> getSectionsByInstructor(String instructorId) throws SQLException {
        List<SectionGetSet> sections = new ArrayList<>();
        String sql = "SELECT * FROM sections WHERE instructor_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, instructorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                sections.add(new SectionGetSet(
                        rs.getString("section_id"),
                        rs.getString("course_id"),
                        rs.getString("instructor_id"),
                        rs.getString("day_time"),
                        rs.getInt("capacity"),
                        rs.getString("semester"),
                        rs.getInt("year"),
                        rs.getDate("drop_deadline")
                ));
            }
        }
        return sections;
    }

    public SectionGetSet getSection(String sectionId) throws SQLException {
        String sql = "SELECT * FROM sections WHERE section_id = ?";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new SectionGetSet(
                        rs.getString("section_id"),
                        rs.getString("course_id"),
                        rs.getString("instructor_id"),
                        rs.getString("day_time"),
                        rs.getInt("capacity"),
                        rs.getString("semester"),
                        rs.getInt("year"),
                        rs.getDate("drop_deadline")
                );
            }
        }
        return null;
    }



}