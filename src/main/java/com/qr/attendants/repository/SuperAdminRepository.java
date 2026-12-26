package com.qr.attendants.repository;

import com.qr.attendants.model.SuperAdmin;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SuperAdminRepository extends MongoRepository<SuperAdmin, String> {
    Optional<SuperAdmin> findBySuperAdminId(Integer superAdminId);
    boolean existsBySuperAdminId(Integer superAdminId);
}
