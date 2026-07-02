package com.example.service;

import com.example.data.CourseDBCon;
import com.example.domain.CourseGetSet;
import java.sql.SQLException;
import java.util.List;

/**
 * The "brain" for course management. The UI calls this class.
 * This class calls the DAO to get data. [cite: 63-64]
 */
public class CourseHelpingServ {

    private CourseDBCon courseDao;

    public CourseHelpingServ() {
        this.courseDao = new CourseDBCon();
    }

    /**
     * Gets all courses for the UI.
     */
    public List<CourseGetSet> getAllCourses() throws SQLException {
        return courseDao.getAllCourses();
    }

    /**
     * Adds a new course.
     */
    public void addCourse(String courseId, String title, int credits) throws SQLException {
        // Validation logic can go here [cite: 81]
        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Course ID cannot be empty.");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be a positive number.");
        }

        CourseGetSet course = new CourseGetSet(courseId, title, credits);
        courseDao.addCourse(course);
    }

    /**
     * Updates an existing course.
     */
    public boolean updateCourse(String courseId, String title, int credits) throws SQLException {
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be a positive number.");
        }

        CourseGetSet course = new CourseGetSet(courseId, title, credits);
        return courseDao.updateCourse(course);
    }

    /**
     * Deletes a course.
     */
    public boolean deleteCourse(String courseId) throws SQLException {
        return courseDao.deleteCourse(courseId);
    }


    /**
     * Gets all course IDs for dropdowns.
     */
    public List<String> getAllCourseIds() throws SQLException {
        return courseDao.getAllCourseIds();
    }
}