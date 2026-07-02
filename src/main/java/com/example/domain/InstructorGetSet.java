package com.example.domain;

import java.util.Date;

/**
 * Represents a single instructor. This is a POJO to hold data.
 */
public class InstructorGetSet {
    private String instructorId;
    private String department;
    private String name;
    private Date dateJoining;
    private String userId;

    public InstructorGetSet() {
    }

    public InstructorGetSet(String instructorId, String name, String department, Date dateJoining, String userId) {
        this.instructorId = instructorId;
        this.department = department;
        this.name = name;
        this.dateJoining = dateJoining;
        this.userId = userId;
    }

    // Getters and Setters

    public String getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(String instructorId) {
        this.instructorId = instructorId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getDateJoining() {
        return dateJoining;
    }

    public void setDateJoining(Date dateJoining) {
        this.dateJoining = dateJoining;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}