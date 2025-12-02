package com.example.cs_3450_actualproject;

public class CourseSectionView {

    private final int sectionId;
    private final int courseId;
    private final String courseNumber;
    private final String courseName;
    private final String typeName;
    private final int credits;

    public CourseSectionView(int sectionId,
                             int courseId,
                             String courseNumber,
                             String courseName,
                             String typeName,
                             int credits) {
        this.sectionId = sectionId;
        this.courseId = courseId;
        this.courseNumber = courseNumber;
        this.courseName = courseName;
        this.typeName = typeName;
        this.credits = credits;
    }

    public int getSectionId() {
        return sectionId;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseNumber() {
        return courseNumber;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getTypeName() {
        return typeName;
    }

    public int getCredits() {
        return credits;
    }
}
