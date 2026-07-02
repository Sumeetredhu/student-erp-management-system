// Save as: com/example/service/EnrollmentService.java
package com.example.service;
import com.example.domain.TimetableEntryGetSet;
import com.example.data.EnrollmentDBCon;
import com.example.domain.EnrollmentGetSet;
import java.util.Date;
import com.example.domain.SectionGetSet;
import com.example.domain.StudentGetSet;
import java.sql.SQLException;
import java.util.List;


public class EnrollmentHelpingServ {

    private EnrollmentDBCon enrollmentDao;
    private StudentHelpingServ studentService;
    private SectionHelpingServ sectionService;

    public EnrollmentHelpingServ() {
        this.enrollmentDao = new EnrollmentDBCon();
        this.studentService = new StudentHelpingServ();
        this.sectionService = new SectionHelpingServ();
    }


    public List<String> getStudentIdsForDropdown() throws SQLException {
        return studentService.getAllStudentIds();
    }

    public List<String> getSectionIdsForDropdown() throws SQLException {
        return sectionService.getAllSectionIds();
    }


    public List<EnrollmentGetSet> getAllEnrollments() throws SQLException {
        return enrollmentDao.getAllEnrollments();
    }


    public void addEnrollment(String enrollmentId, String studentId, String sectionId, String status) throws Exception {
        if (enrollmentId == null || enrollmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Enrollment ID cannot be empty.");
        }

        int capacity = sectionService.getSectionCapacity(sectionId);
        if (capacity == -1) {
            throw new Exception("Selected section (" + sectionId + ") does not exist.");
        }

        int currentCount = enrollmentDao.getEnrollmentCountBySection(sectionId);

        if (currentCount >= capacity) {
            throw new Exception("Section is full. (Capacity: " + capacity + ", Enrolled: " + currentCount + ")");
        }

        EnrollmentGetSet enrollment = new EnrollmentGetSet(enrollmentId, studentId, sectionId, status);
        try {
            enrollmentDao.addEnrollment(enrollment);
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("This student is already registered for this section.");
            }
            throw e;
        }
    }

    /**
     * Updates an existing enrollment.
     */
    public boolean updateEnrollment(String enrollmentId, String studentId, String sectionId, String status) throws SQLException {
        EnrollmentGetSet enrollment = new EnrollmentGetSet(enrollmentId, studentId, sectionId, status);
        return enrollmentDao.updateEnrollment(enrollment);
    }

    /**
     * Deletes an enrollment.
     */
    public boolean deleteEnrollment(String enrollmentId) throws SQLException {
        return enrollmentDao.deleteEnrollment(enrollmentId);
    }


    /**
     * Gets all enrollment IDs for dropdowns.
     */
    public List<String> getAllEnrollmentIds() throws SQLException {
        return enrollmentDao.getAllEnrollmentIds();
    }



    /**
     * Allows a student to register for a section.
     * Enforces duplicate and capacity checks.
     */
    public void registerStudentForSection(String studentId, String sectionId) throws Exception {
        //  Check for duplicates
        if (enrollmentDao.isStudentEnrolled(studentId, sectionId)) {
            throw new Exception("You are already registered in this section."); // [cite: 115, 117]
        }

        //  Check capacity
        int capacity = sectionService.getSectionCapacity(sectionId);
        if (capacity == -1) {
            throw new Exception("Selected section (" + sectionId + ") does not exist.");
        }
        int currentCount = enrollmentDao.getEnrollmentCountBySection(sectionId);
        if (currentCount >= capacity) {
            throw new Exception("Section is full. (Capacity: " + capacity + ", Enrolled: " + currentCount + ")"); // [cite: 119, 120]
        }

        //  create and add enrollment
        // Create a unique, predictable ID
        String enrollmentId = "ENR_" + studentId + "_" + sectionId;
        EnrollmentGetSet enrollment = new EnrollmentGetSet(enrollmentId, studentId, sectionId, "Registered");
        enrollmentDao.addEnrollment(enrollment);
    }

    /**
     * Allows a student to drop a section.
     */
    public boolean dropStudentFromSection(String studentId, String sectionId) throws Exception {
        // 1. Get the section details
        SectionGetSet section = sectionService.getSection(sectionId);
        if (section == null) {
            throw new Exception("Section not found.");
        }

        // Get the deadline and today's date
        Date deadline = section.getDropDeadline();
        Date today = new Date(); // Gets the current date and time

        //  Check the deadline
        if (deadline == null) {
            //  no deadline is set, allow the drop (or you could block it)
        } else if (today.after(deadline)) {
            throw new Exception("Drop deadline has passed (" + deadline.toString() + "). Cannot drop section.");
        }

        //  Deadline check passed, proceed with drop
        return enrollmentDao.deleteEnrollmentByStudentAndSection(studentId, sectionId);
    }

    /**
     * Gets all enrollments for a specific student.
     */
    public List<EnrollmentGetSet> getEnrollmentsByStudent(String studentId) throws SQLException {
        return enrollmentDao.getEnrollmentsByStudent(studentId);
    }


    public List<TimetableEntryGetSet> getTimetableForStudent(String studentId) throws SQLException {
        return enrollmentDao.getTimetableForStudent(studentId);
    }

    public List<StudentGetSet> getEnrolledStudentsBySection(String sectionId) throws SQLException {
        return enrollmentDao.getEnrolledStudentsBySection(sectionId);
    }
}