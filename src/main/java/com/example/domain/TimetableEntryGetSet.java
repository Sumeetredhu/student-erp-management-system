package com.example.domain;


public class TimetableEntryGetSet {
    private String courseId;
    private String courseTitle;
    private String sectionId;
    private String dayTime;
    private String instructorName;
    private String status;

    public TimetableEntryGetSet(String courseId, String courseTitle, String sectionId, String dayTime, String instructorName, String status) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.sectionId = sectionId;
        this.dayTime = dayTime;
        this.instructorName = instructorName;
        this.status = status;
    }

    //  Getters
    public String getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getSectionId() { return sectionId; }
    public String getDayTime() { return dayTime; }
    public String getInstructorName() { return instructorName; }
    public String getStatus() { return status; }
}