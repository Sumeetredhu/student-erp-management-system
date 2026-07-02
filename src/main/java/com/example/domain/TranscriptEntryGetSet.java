package com.example.domain;


public class TranscriptEntryGetSet {
    private String courseCode;
    private String courseTitle;
    private int credits;
    private String finalGrade;
    private String semester;
    private int year;

    public TranscriptEntryGetSet(String courseCode, String courseTitle, int credits, String finalGrade, String semester, int year) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.credits = credits;
        this.finalGrade = finalGrade;
        this.semester = semester;
        this.year = year;
    }

    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public int getCredits() { return credits; }
    public String getFinalGrade() { return finalGrade; }
    public String getSemester() { return semester; }
    public int getYear() { return year; }

    /**
     * Helper method to get the CSV header row.
     */
    public static String getCsvHeader() {
        return "CourseCode,CourseTitle,Credits,Grade,Semester,Year\n";
    }

    /**
     * Helper method to convert this entry to a single CSV row.
     */
    public String toCsvRow() {
        String grade = (finalGrade != null) ? finalGrade : "N/A";

        String title = "\"" + courseTitle.replace("\"", "\"\"") + "\"";

        return String.join(",",
                courseCode,
                title,
                String.valueOf(credits),
                grade,
                semester,
                String.valueOf(year)) + "\n";
    }
}