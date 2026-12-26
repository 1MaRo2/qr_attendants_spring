package com.qr.attendants.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "student attendances")
public class StudentAttendance {
    @Id
    private String id;
    private String subject;
    private String date;
    private String studentQrId; // maps original "id" field in legacy schema

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStudentQrId() { return studentQrId; }
    public void setStudentQrId(String studentQrId) { this.studentQrId = studentQrId; }
}
