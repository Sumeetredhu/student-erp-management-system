package com.example.domain;


public class StudentGetSet {
    private String studentId;
    private int rollNo;
    private String programme;
    private int year;
    private String userId; // Foreign key to users_auth

    public StudentGetSet() {
    }

    public StudentGetSet(String studentId, int rollNo, String programme, int year, String userId) {
        this.studentId = studentId;
        this.rollNo = rollNo;
        this.programme = programme;
        this.year = year;
        this.userId = userId;
    }

    //Getters and Setters

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public int getRollNo() {
        return rollNo;
    }

    public void setRollNo(int rollNo) {
        this.rollNo = rollNo;
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        this.programme = programme;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}