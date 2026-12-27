package com.qr.attendants.repository;

import com.qr.attendants.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByMaterialCode(Integer materialCode);
    boolean existsByMaterialCode(Integer materialCode);
}
