package com.example.service;

import com.example.data.StudentDBCon;
import com.example.domain.StudentGetSet;
import java.sql.SQLException;
import java.util.List;

public class StudentHelpingServ {

    private StudentDBCon studentDao;

    public StudentHelpingServ() {
        this.studentDao = new StudentDBCon();
    }

    /**
     * Gets all students for the UI.
     */
    public List<StudentGetSet> getAllStudents() throws SQLException {
        return studentDao.getAllStudents();
    }

    /**
     * Adds a new student.
     */
    public void addStudent(String studentId, int rollNo, String programme, int year, String adminUserId) throws SQLException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (programme == null || programme.trim().isEmpty()) {
            throw new IllegalArgumentException("Programme cannot be empty.");
        }
        if (year <= 0 || rollNo <= 0) {
            throw new IllegalArgumentException("Year and Roll No must be positive numbers.");
        }
        if (adminUserId == null || adminUserId.trim().isEmpty()) {
            throw new IllegalArgumentException("Admin user ID not found.");
        }

        StudentGetSet student = new StudentGetSet(studentId, rollNo, programme, year, adminUserId);
        studentDao.addStudent(student);
    }

    /**
     * Updates an existing student.
     */
    public boolean updateStudent(String studentId, int rollNo, String programme, int year, String adminUserId) throws SQLException {
        if (year <= 0 || rollNo <= 0) {
            throw new IllegalArgumentException("Year and Roll No must be positive numbers.");
        }

        StudentGetSet student = new StudentGetSet(studentId, rollNo, programme, year, adminUserId);
        return studentDao.updateStudent(student);
    }

    /**
     * Deletes a student.
     */
    public boolean deleteStudent(String studentId) throws SQLException {
        // You could add a rule here: "check if student has enrollments first"
        return studentDao.deleteStudent(studentId);
    }

    /**
     * Gets all student IDs for dropdowns.
     * Called by EnrollmentService
     */
    public List<String> getAllStudentIds() throws SQLException {
        return studentDao.getAllStudentIds();
    }
}