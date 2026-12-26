package com.qr.attendants.repository;

import com.qr.attendants.model.Doctor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DoctorRepository extends MongoRepository<Doctor, String> {
    Optional<Doctor> findByDoctorId(Integer doctorId);
    boolean existsByDoctorId(Integer doctorId);
}
