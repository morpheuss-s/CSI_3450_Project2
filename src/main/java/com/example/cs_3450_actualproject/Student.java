package com.example.cs_3450_actualproject;

public class Student {

    private final int studentId;
    private final String firstName;
    private final String lastName;
    private final String majorName;

    public Student(int studentId, String firstName, String lastName, String majorName) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.majorName = majorName;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getMajorName() {
        return majorName;
    }

    @Override
    public String toString() {
        return studentId + " - " + firstName + " " + lastName;
    }
}
