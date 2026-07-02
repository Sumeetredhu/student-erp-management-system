// Save as: com/example/service/GradeService.java
package com.example.service;
import com.example.domain.StudentGradeEntryGetSet;
import com.example.data.GradeDBCon;
import com.example.domain.GradeGetSet;
import java.sql.SQLException;
import java.util.List;


public class GradeHelpingServ {

    private GradeDBCon gradeDao;
    private EnrollmentHelpingServ enrollmentService;
    private SettingHelpingServ settingService;

    public GradeHelpingServ() {
        this.gradeDao = new GradeDBCon();
        this.enrollmentService = new EnrollmentHelpingServ();
        this.settingService = new SettingHelpingServ();
    }
    // Helper for Maintenance Mode
    private void checkMaintenanceMode() throws MaintenanceModeException, SQLException {
        if (settingService.isMaintenanceModeOn()) {
            throw new MaintenanceModeException("Maintenance Mode is ON. Grade changes are disabled.");
        }
    }

    // Methods for UI Dropdowns

    public List<String> getEnrollmentIdsForDropdown() throws SQLException {
        return enrollmentService.getAllEnrollmentIds();
    }

    // Methods for Grade

    public List<GradeGetSet> getAllGrades() throws SQLException {
        return gradeDao.getAllGrades();
    }

    public void addGrade(String gradeId, String enrollmentId, String component, int score, String finalGrade) throws Exception {
        checkMaintenanceMode(); // <-- CHECK ADDED

        // Validation
        if (gradeId == null || gradeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Grade ID cannot be empty.");
        }
        if (component == null || component.trim().isEmpty()) {
            throw new IllegalArgumentException("Component (e.g., Quiz) cannot be empty.");
        }
        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }

        GradeGetSet grade = new GradeGetSet(gradeId, enrollmentId, component, score, finalGrade);
        gradeDao.addGrade(grade);
    }

    public boolean updateGrade(String gradeId, String enrollmentId, String component, int score, String finalGrade) throws Exception {
        checkMaintenanceMode();

        // Validation
        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }

        GradeGetSet grade = new GradeGetSet(gradeId, enrollmentId, component, score, finalGrade);
        return gradeDao.updateGrade(grade);
    }

    public boolean deleteGrade(String gradeId) throws Exception {
        checkMaintenanceMode();
        return gradeDao.deleteGrade(gradeId);
    }

    public double getAverageScore() throws SQLException {
        return gradeDao.getAverageScore();
    }


    /**
     * Gets all grade components for a specific student.
     */
    public List<GradeGetSet> getGradesByStudent(String studentId) throws SQLException {
        return gradeDao.getGradesByStudent(studentId);
    }

    /**
     * Gets all grade components for an instructor's sections.
     */
    public List<GradeGetSet> getGradesByInstructor(String instructorId) throws SQLException {
        return gradeDao.getGradesByInstructor(instructorId);
    }

    public List<GradeGetSet> getGradesByEnrollment(String enrollmentId) throws SQLException {
        return gradeDao.getGradesByEnrollment(enrollmentId);
    }

    public void saveFinalGrade(String enrollmentId, int score, String letterGrade) throws Exception {
        checkMaintenanceMode(); // Check for maintenance
        gradeDao.upsertFinalGrade(enrollmentId, score, letterGrade);
    }


    public List<GradeGetSet> getGradesBySection(String sectionId) throws SQLException {
        return gradeDao.getGradesBySection(sectionId);
    }



    public List<StudentGradeEntryGetSet> getStudentGradesWithCourse(String studentId) throws SQLException {
        return gradeDao.getStudentGradesWithCourse(studentId);
    }
}