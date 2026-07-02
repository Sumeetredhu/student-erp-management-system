// Save as: com/example/domain/Section.java
package com.example.domain;
import java.util.Date;

public class SectionGetSet {
    private String sectionId;
    private String courseId;
    private String instructorId;
    private String dayTime;
    private int capacity; // Capacity should be an integer
    private String semester;
    private int year;
    private Date dropDeadline;
    // --- Constructors ---
    public SectionGetSet() {
    }

    public SectionGetSet(String sectionId, String courseId, String instructorId, String dayTime, int capacity, String semester, int year, Date dropDeadLine) {
        this.sectionId = sectionId;
        this.courseId = courseId;
        this.instructorId = instructorId;
        this.dayTime = dayTime;
        this.capacity = capacity;
        this.semester = semester;
        this.year = year;
        this.dropDeadline=dropDeadLine;
    }

    // --- Getters and Setters ---

    public String getSectionId() {
        return sectionId;
    }

    public void setSectionId(String sectionId) {
        this.sectionId = sectionId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(String instructorId) {
        this.instructorId = instructorId;
    }

    public String getDayTime() {
        return dayTime;
    }

    public void setDayTime(String dayTime) {
        this.dayTime = dayTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public Date getDropDeadline() {
        return dropDeadline;
    }

    public void setDropDeadline(Date dropDeadline) {
        this.dropDeadline = dropDeadline;
    }
}