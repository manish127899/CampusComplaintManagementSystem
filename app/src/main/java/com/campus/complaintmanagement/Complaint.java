package com.campus.complaintmanagement;

import java.io.Serializable;

/**
 * Model class representing a single campus complaint record.
 * Matches all required fields stored in the SQLite complaints table.
 */
public class Complaint implements Serializable {

    private String complaintId;
    private String studentName;
    private String enrollmentNumber;
    private String department;
    private String semester;
    private String category;
    private String subject;
    private String description;
    private String complaintDate;
    private String status;

    public Complaint() {
    }

    public Complaint(String complaintId,
                     String studentName,
                     String enrollmentNumber,
                     String department,
                     String semester,
                     String category,
                     String subject,
                     String description,
                     String complaintDate,
                     String status) {
        this.complaintId = complaintId;
        this.studentName = studentName;
        this.enrollmentNumber = enrollmentNumber;
        this.department = department;
        this.semester = semester;
        this.category = category;
        this.subject = subject;
        this.description = description;
        this.complaintDate = complaintDate;
        this.status = status;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEnrollmentNumber() {
        return enrollmentNumber;
    }

    public void setEnrollmentNumber(String enrollmentNumber) {
        this.enrollmentNumber = enrollmentNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getComplaintDate() {
        return complaintDate;
    }

    public void setComplaintDate(String complaintDate) {
        this.complaintDate = complaintDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
