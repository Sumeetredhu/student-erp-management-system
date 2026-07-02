package com.example.domain;

public class StudentGradeEntryGetSet {
    private String courseId;
    private String component;
    private int score;
    private String finalGrade;

    public StudentGradeEntryGetSet(String courseId, String component, int score, String finalGrade) {
        this.courseId = courseId;
        this.component = component;
        this.score = score;
        this.finalGrade = finalGrade;
    }

    public String getCourseId() { return courseId; }
    public String getComponent() { return component; }
    public int getScore() { return score; }
    public String getFinalGrade() { return finalGrade; }
}