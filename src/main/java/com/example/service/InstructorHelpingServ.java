package com.example.service;

import com.example.data.InstructorDBCon;
import com.example.domain.InstructorGetSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * The "brain" for instructor management. [cite_start]The UI calls this class. [cite: 63-64]
 */
public class InstructorHelpingServ {

    private InstructorDBCon instructorDao;

    public InstructorHelpingServ() {
        this.instructorDao = new InstructorDBCon();
    }

    /**
     * Gets all instructors for the UI.
     */
    public List<InstructorGetSet> getAllInstructors() throws SQLException {
        return instructorDao.getAllInstructors();
    }

    /**
     * Adds a new instructor.
     */
    public void addInstructor(String instructorId, String name, String department, Date dateJoining, String adminUserId) throws SQLException {
        // --- Validation ---
        if (instructorId == null || instructorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Instructor ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Instructor Name cannot be empty.");
        }
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }

        InstructorGetSet instructor = new InstructorGetSet(instructorId, name, department, dateJoining, adminUserId);
        instructorDao.addInstructor(instructor);
    }

    /**
     * Updates an existing instructor.
     */
    public boolean updateInstructor(String instructorId, String name, String department, Date dateJoining, String adminUserId) throws SQLException {
        // --- Validation ---
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Instructor Name cannot be empty.");
        }

        InstructorGetSet instructor = new InstructorGetSet(instructorId, name, department, dateJoining, adminUserId);
        return instructorDao.updateInstructor(instructor);
    }

    /**
     * Deletes an instructor.
     */
    public boolean deleteInstructor(String instructorId) throws SQLException {
        // You could add a rule here: "check if instructor is assigned to sections first"
        return instructorDao.deleteInstructor(instructorId);
    }


    /**
     * Gets all instructor IDs for dropdowns.
     */
    public List<String> getAllInstructorIds() throws SQLException {
        return instructorDao.getAllInstructorIds();
    }
}