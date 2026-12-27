package com.qr.attendants.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_attendance", uniqueConstraints = @UniqueConstraint(name = "uk_attendance_student_topic", columnNames = {"student_id", "topic_id"}))
public class StudentAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    /** Legacy fields kept for compatibility with the original attendance schema. */
    @Column(name = "subject")
    private String subject;

    @Column(name = "attendance_date")
    private String date;

    @Column(name = "student_qr_id")
    private String studentQrId;

    @Column(name = "attended_at")
    private Instant attendedAt;

    @PrePersist
    void onCreate() {
        if (attendedAt == null) attendedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public Topic getTopic() { return topic; }
    public void setTopic(Topic topic) { this.topic = topic; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStudentQrId() { return studentQrId; }
    public void setStudentQrId(String studentQrId) { this.studentQrId = studentQrId; }
    public Instant getAttendedAt() { return attendedAt; }
    public void setAttendedAt(Instant attendedAt) { this.attendedAt = attendedAt; }
}
