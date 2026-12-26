package com.qr.attendants.repository;

import com.qr.attendants.model.Matrial;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface MatrialRepository extends MongoRepository<Matrial, String> {
    Optional<Matrial> findByMaterialId(Integer materialId);
    boolean existsByMaterialId(Integer materialId);
}
