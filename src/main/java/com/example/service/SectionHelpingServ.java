package com.example.service;
import java.util.Date;
import com.example.data.SectionDBCon;
import com.example.domain.SectionGetSet;
import java.sql.SQLException;
import java.util.List;


public class SectionHelpingServ {

    private SectionDBCon sectionDao;
    private CourseHelpingServ courseService;
    private InstructorHelpingServ instructorService;

    public SectionHelpingServ() {
        this.sectionDao = new SectionDBCon();
        this.courseService = new CourseHelpingServ();
        this.instructorService = new InstructorHelpingServ();
    }

    // Methods for UI Dropdowns

    public List<String> getCourseIdsForDropdown() throws SQLException {
        return courseService.getAllCourseIds();
    }

    public List<String> getInstructorIdsForDropdown() throws SQLException {
        return instructorService.getAllInstructorIds();
    }

    // Methods for Section

    public List<SectionGetSet> getAllSections() throws SQLException {
        return sectionDao.getAllSections();
    }

    public void addSection(String sectionId, String courseId, String instructorId, String dayTime, int capacity, String semester, int year,Date dropDeadLine) throws SQLException {
        if (sectionId == null || sectionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Section ID cannot be empty.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive number.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Year must be a valid 4-digit number.");
        }

        SectionGetSet section = new SectionGetSet(sectionId, courseId, instructorId, dayTime, capacity, semester, year, dropDeadLine);
        sectionDao.addSection(section);
    }

    public boolean updateSection(String sectionId, String courseId, String instructorId, String dayTime, int capacity, String semester, int year,Date dropDeadline) throws SQLException {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive number.");
        }

        SectionGetSet section = new SectionGetSet(sectionId, courseId, instructorId, dayTime, capacity, semester, year, dropDeadline);
        return sectionDao.updateSection(section);
    }

    public boolean deleteSection(String sectionId) throws SQLException {
        return sectionDao.deleteSection(sectionId);
    }

    public SectionGetSet getSection(String sectionId) throws SQLException {
        return sectionDao.getSection(sectionId);
    }
    /**
     * Gets all section IDs for dropdowns.
     */
    public List<String> getAllSectionIds() throws SQLException {
        return sectionDao.getAllSectionIds();
    }

    /**
     * Gets the capacity for a specific section.
     */
    public int getSectionCapacity(String sectionId) throws SQLException {
        return sectionDao.getSectionCapacity(sectionId);
    }

    /**
     * Gets all sections assigned to a specific instructor.
     */
    public List<SectionGetSet> getSectionsByInstructor(String instructorId) throws SQLException {
        return sectionDao.getSectionsByInstructor(instructorId);
    }
}