package com.javachain.model;

import java.util.UUID;

public class Certificate {
    private String certificateId;
    private String studentName;
    private String courseName;
    private String instituteName;
    private String grade;
    private String issueDate; // ISO string or simple date

    public Certificate(String studentName, String courseName, String instituteName, String grade, String issueDate) {
        // Use UUID for simple unique id (could be deterministic in advanced version)
        this.certificateId = "CERT-" + UUID.randomUUID().toString();
        this.studentName = studentName;
        this.courseName = courseName;
        this.instituteName = instituteName;
        this.grade = grade;
        this.issueDate = issueDate;
    }

    // Default constructor for JSON (Gson)
    public Certificate() {}

    public String getCertificateId() { return certificateId; }
    public String getStudentName() { return studentName; }
    public String getCourseName() { return courseName; }
    public String getInstituteName() { return instituteName; }
    public String getGrade() { return grade; }
    public String getIssueDate() { return issueDate; }

    public String toDataString() {
        // used for hashing inside Block
        return certificateId + "|" + studentName + "|" + courseName + "|" + instituteName + "|" + grade + "|" + issueDate;
    }

    @Override
    public String toString() {
        return String.format("ID: %s\nStudent: %s\nCourse: %s\nInstitute: %s\nGrade: %s\nIssued: %s",
                certificateId, studentName, courseName, instituteName, grade, issueDate);
    }
}
