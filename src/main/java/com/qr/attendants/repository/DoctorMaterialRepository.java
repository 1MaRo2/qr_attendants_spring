package com.qr.attendants.repository;

import com.qr.attendants.model.DoctorMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorMaterialRepository extends JpaRepository<DoctorMaterial, DoctorMaterial.Key> {
    List<DoctorMaterial> findByDoctorId(Long doctorId);
    boolean existsByDoctorIdAndMaterialId(Long doctorId, Long materialId);
}
