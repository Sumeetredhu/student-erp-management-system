package com.example.service;

import com.example.domain.GradeGetSet;
import com.example.domain.SectionGetSet;
import java.sql.SQLException;
import java.util.List;


public class InstructorDashboardServ {

    private SectionHelpingServ sectionService;
    private GradeHelpingServ gradeService;
    private SettingHelpingServ settingService;

    public InstructorDashboardServ() {
        this.sectionService = new SectionHelpingServ();
        this.gradeService = new GradeHelpingServ();
        this.settingService = new SettingHelpingServ();
    }

    /**
     * Checks if maintenance mode is on. If so, throws an exception.
     * This is used for any "write" operations.
     */
    public void checkMaintenanceMode() throws MaintenanceModeException, SQLException {
        if (settingService.isMaintenanceModeOn()) {
            throw new MaintenanceModeException("Maintenance Mode is ON. Changes are disabled.");
        }
    }

    // --- Public methods for the UI ---

    public List<SectionGetSet> getMySections(String instructorId) throws SQLException {
        return sectionService.getSectionsByInstructor(instructorId);
    }

    public List<GradeGetSet> getMyGrades(String instructorId) throws SQLException {
        return gradeService.getGradesByInstructor(instructorId);
    }

    /**
     * Computes simple stats for the instructor's sections.
     */
    /**
     * Computes simple stats, but ONLY uses the "Final" grade component
     * to give class average.
     */
    public String getMyStats(String instructorId) throws SQLException {
        List<GradeGetSet> myGrades = getMyGrades(instructorId);

        if (myGrades.isEmpty()) {
            return "No grades found.";
        }

        double totalFinalScore = 0;
        int finalGradeCount = 0;

        for (GradeGetSet g : myGrades) {
            // Only look at the "Final" grade
            if ("Final".equalsIgnoreCase(g.getComponent())) {
                totalFinalScore += g.getScore();
                finalGradeCount++;
            }
        }

        if (finalGradeCount == 0) {
            return "No 'Final' grades have been computed yet.";
        }

        double classAverage = totalFinalScore / finalGradeCount;

        return String.format("Class Statistics (Final Grades Only):\n" +
                        "- Total Students Graded: %d\n" +
                        "- Class Average: %.2f%%",
                finalGradeCount, classAverage);
    }
}