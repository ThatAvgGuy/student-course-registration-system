package com.example.registration.model;

public class RegistrationRecord {
    private String courseCode;
    private String registeredAt; // ISO-8601 timestamp

    public RegistrationRecord() {}

    public RegistrationRecord(String courseCode, String registeredAt) {
        this.courseCode = courseCode;
        this.registeredAt = registeredAt;
    }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
}
