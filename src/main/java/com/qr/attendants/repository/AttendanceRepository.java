package com.qr.attendants.repository;

import com.qr.attendants.model.StudentAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<StudentAttendance, Long> {
    boolean existsByStudentIdAndTopicId(Long studentId, Long topicId);
    List<StudentAttendance> findByStudentId(Long studentId);
    List<StudentAttendance> findByTopicId(Long topicId);
}
