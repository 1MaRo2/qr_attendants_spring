package com.qr.attendants.repository;

import com.qr.attendants.model.Admin;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AdminRepository extends MongoRepository<Admin, String> {
    Optional<Admin> findByAdminId(Integer adminId);
    boolean existsByAdminId(Integer adminId);
}
