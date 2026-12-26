package com.qr.attendants.repository;

import com.qr.attendants.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends MongoRepository<Student, String> {
    Optional<Student> findByStudentId(Integer studentId);
    List<Student> findByLevel(Integer level);
    boolean existsByStudentId(Integer studentId);
}
