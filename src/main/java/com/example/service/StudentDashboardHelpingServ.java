// Save as: com/example/service/StudentDashboardService.java
package com.example.service;
import com.example.domain.StudentGradeEntryGetSet;
import com.example.domain.SectionGetSet;
import java.sql.SQLException;
import java.util.List;
import com.example.domain.TimetableEntryGetSet;

public class StudentDashboardHelpingServ {

    private SectionHelpingServ sectionService;
    private EnrollmentHelpingServ enrollmentService;
    private GradeHelpingServ gradeService;
    private SettingHelpingServ settingService;

    public StudentDashboardHelpingServ() {
        this.sectionService = new SectionHelpingServ();
        this.enrollmentService = new EnrollmentHelpingServ();
        this.gradeService = new GradeHelpingServ();
        this.settingService = new SettingHelpingServ();
    }

    /**
     * Checks if maintenance mode is on. If so, throws an exception.
     */
    private void checkMaintenanceMode() throws MaintenanceModeException, SQLException {
        if (settingService.isMaintenanceModeOn()) {
            throw new MaintenanceModeException("Maintenance Mode is ON. Changes are disabled."); // [cite: 18, 138, 157]
        }
    }

    // Public methods for the UI

    public List<SectionGetSet> getAvailableSections() throws SQLException {
        return sectionService.getAllSections();
    }


    public List<TimetableEntryGetSet> getMyTimetable(String studentId) throws SQLException {
        return enrollmentService.getTimetableForStudent(studentId);
    }

    public List<StudentGradeEntryGetSet> getMyGrades(String studentId) throws SQLException {
        return gradeService.getStudentGradesWithCourse(studentId);
    }

    public void registerForSection(String studentId, String sectionId) throws Exception {
        checkMaintenanceMode(); // Check maintenance first

        enrollmentService.registerStudentForSection(studentId, sectionId); // [cite: 27]
    }

    public void dropSection(String studentId, String sectionId) throws Exception {
        checkMaintenanceMode(); // Check maintenance first

        boolean success = enrollmentService.dropStudentFromSection(studentId, sectionId); // [cite: 28]
        if (!success) {
            throw new Exception("You are not enrolled in this section.");
        }
    }
}