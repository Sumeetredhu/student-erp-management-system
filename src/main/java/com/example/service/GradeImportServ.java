package com.example.service;

import com.example.domain.StudentGetSet;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeImportServ {

    private EnrollmentHelpingServ enrollmentService;
    private InstructorGradebookServ gradebookService;

    public GradeImportServ() {
        this.enrollmentService = new EnrollmentHelpingServ();
        this.gradebookService = new InstructorGradebookServ();
    }

    /**
     * Reads a CSV file and updates grades for the given section.
     * Expected CSV Format: StudentID,Component,Score
     */
    public String importGradesFromCsv(File csvFile, String sectionId) throws Exception {
        int successCount = 0;
        int failCount = 0;
        StringBuilder errorLog = new StringBuilder();

        // Fetch all students in this section to map StudentID -> EnrollmentID
        List<StudentGetSet> students = enrollmentService.getEnrolledStudentsBySection(sectionId);
        Map<String, String> studentMap = new HashMap<>();

        for (StudentGetSet s : students) {
            // We stored enrollment_id in the 'programme' field in our DAO hack
            studentMap.put(s.getStudentId(), s.getProgramme());
        }

        //  Read the CSV line by line
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;


            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");

                if (values.length < 3) continue;
                if (values[0].trim().equalsIgnoreCase("StudentID")) continue; // Skip header

                String studentId = values[0].trim();
                String component = values[1].trim();
                String scoreStr = values[2].trim();

                String enrollmentId = studentMap.get(studentId);

                if (enrollmentId != null) {
                    try {
                        int score = Integer.parseInt(scoreStr);
                        // Use the gradebook service to save
                        gradebookService.addOrUpdateGrade(null, enrollmentId, component, score, ""); // Final grade empty for components
                        successCount++;
                    } catch (NumberFormatException e) {
                        failCount++;
                        errorLog.append("Invalid score for ").append(studentId).append("\n");
                    } catch (Exception e) {
                        failCount++;
                        errorLog.append("Error saving ").append(studentId).append(": ").append(e.getMessage()).append("\n");
                    }
                } else {
                    failCount++;
                    errorLog.append("Student not found in section: ").append(studentId).append("\n");
                }
            }
        }

        return "Import Complete!\nSuccess: " + successCount + "\nFailed: " + failCount + "\n\n" + errorLog.toString();
    }
}