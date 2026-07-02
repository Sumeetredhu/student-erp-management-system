package com.example.service;

import com.example.domain.GradeGetSet;
import com.example.domain.SectionGetSet;
import com.example.domain.StudentGetSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public class InstructorGradebookServ {

    private SectionHelpingServ sectionService;
    private EnrollmentHelpingServ enrollmentService;
    private GradeHelpingServ gradeService;
    private SettingHelpingServ settingService;

    public InstructorGradebookServ() {
        this.sectionService = new SectionHelpingServ();
        this.enrollmentService = new EnrollmentHelpingServ();
        this.gradeService = new GradeHelpingServ();
        this.settingService = new SettingHelpingServ();
    }

    /**
     * Checks if maintenance mode is on.
     */
    public void checkMaintenanceMode() throws MaintenanceModeException, SQLException {
        if (settingService.isMaintenanceModeOn()) {
            throw new MaintenanceModeException("Maintenance Mode is ON. Changes are disabled.");
        }
    }

    // methods for the UI

    public List<SectionGetSet> getMySections(String instructorId) throws SQLException {
        return sectionService.getSectionsByInstructor(instructorId);
    }

    public List<StudentGetSet> getEnrolledStudents(String sectionId) throws SQLException {
        return enrollmentService.getEnrolledStudentsBySection(sectionId);
    }

    public List<GradeGetSet> getGradesForStudent(String enrollmentId) throws SQLException {
        return gradeService.getGradesByEnrollment(enrollmentId);
    }

    public void addOrUpdateGrade(String gradeId, String enrollmentId, String component, int score, String finalGrade) throws Exception {
        // Check maintenance first
        checkMaintenanceMode();

        if (gradeId == null || gradeId.trim().isEmpty()) {
            String newGradeId = "G_" + UUID.randomUUID().toString().substring(0, 8);
            gradeService.addGrade(newGradeId, enrollmentId, component, score, finalGrade);
        } else {
            gradeService.updateGrade(gradeId, enrollmentId, component, score, finalGrade);
        }
    }

    public void deleteGrade(String gradeId) throws Exception {
        // Check maintenance first
        checkMaintenanceMode();

        if (gradeId == null || gradeId.isEmpty()) {
            throw new IllegalArgumentException("No grade selected to delete.");
        }
        gradeService.deleteGrade(gradeId);
    }

    /**
     * Calculates and saves the final grade based on a weighting rule.
     */
    public String computeFinalGrade(String enrollmentId, int quizWeight, int midtermWeight, int endSemWeight) throws Exception {
        // Check maintenance first
        checkMaintenanceMode();

        if (quizWeight + midtermWeight + endSemWeight != 100) {
            throw new IllegalArgumentException("Weights must add up to 100.");
        }

        List<GradeGetSet> grades = getGradesForStudent(enrollmentId);

        int quizScore = 0;
        int midtermScore = 0;
        int endSemScore = 0;

        // Simple matching logic
        for (GradeGetSet g : grades) {
            if (g.getComponent().equalsIgnoreCase("quiz")) {
                quizScore = g.getScore();
            } else if (g.getComponent().equalsIgnoreCase("midterm")) {
                midtermScore = g.getScore();
            } else if (g.getComponent().equalsIgnoreCase("end-sem")) {
                endSemScore = g.getScore();
            }
        }

        double finalScore = (quizScore * (quizWeight / 100.0)) +
                (midtermScore * (midtermWeight / 100.0)) +
                (endSemScore * (endSemWeight / 100.0));

        int finalScoreInt = (int) Math.round(finalScore);

        String letterGrade;
        if (finalScoreInt >= 90) letterGrade = "A";
        else if (finalScoreInt >= 80) letterGrade = "B";
        else if (finalScoreInt >= 70) letterGrade = "C";
        else if (finalScoreInt >= 60) letterGrade = "D";
        else letterGrade = "F";

        gradeService.saveFinalGrade(enrollmentId, finalScoreInt, letterGrade);

        return letterGrade + " (" + finalScoreInt + "%)";
    }

    /**
     * Calculates detailed statistics grouped by Component type.
     *  groups by "Quiz", "Midterm", "Final", etc.
     */
    public String getSectionStats(String sectionId) throws SQLException {
        List<GradeGetSet> grades = gradeService.getGradesBySection(sectionId);

        if (grades.isEmpty()) {
            return "No grades recorded for this section yet.";
        }

        // Map Key = Component Name (e.g. "Quiz"), Map Value = List of scores
        Map<String, List<Integer>> componentMap = new HashMap<>();

        for (GradeGetSet g : grades) {
            String compName = g.getComponent().toUpperCase(); // Normalize to uppercase
            componentMap.putIfAbsent(compName, new ArrayList<>());
            componentMap.get(compName).add(g.getScore());
        }

        // Build the report string
        StringBuilder report = new StringBuilder();
        report.append("Class Statistics for Section: ").append(sectionId).append("\n");

        for (String component : componentMap.keySet()) {
            List<Integer> scores = componentMap.get(component);

            double sum = 0;
            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;

            for (int score : scores) {
                sum += score;
                if (score < min) min = score;
                if (score > max) max = score;
            }

            double average = sum / scores.size();

            report.append(String.format("COMPONENT: %s\n", component));
            report.append(" - Students Graded: ").append(scores.size()).append("\n");
            report.append(String.format(" - Average Score:   %.2f\n", average));
            report.append(" - Highest Score:   ").append(max).append("\n");
            report.append(" - Lowest Score:    ").append(min).append("\n");
            report.append("\n");
        }

        return report.toString();
    }
}