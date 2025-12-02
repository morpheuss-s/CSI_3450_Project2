package com.example.cs_3450_actualproject;

public class Course {

    private final int courseId;
    private final String courseName;
    private final String courseNumber;
    private final int credits;
    private final String typeName;
    private final String termName;
    private final String instructorName;

    public Course(int courseId,
                  String courseName,
                  String courseNumber,
                  int credits,
                  String typeName,
                  String termName,
                  String instructorName) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseNumber = courseNumber;
        this.credits = credits;
        this.typeName = typeName;
        this.termName = termName;
        this.instructorName = instructorName;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseNumber() {
        return courseNumber;
    }

    public int getCredits() {
        return credits;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getTermName() {
        return termName;
    }

    public String getInstructorName() {
        return instructorName;
    }
}
