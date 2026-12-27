package com.qr.attendants.repository;

import com.qr.attendants.model.StudentMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentMaterialRepository extends JpaRepository<StudentMaterial, StudentMaterial.Key> {
    List<StudentMaterial> findByStudentId(Long studentId);
    List<StudentMaterial> findByMaterialId(Long materialId);
    boolean existsByStudentIdAndMaterialId(Long studentId, Long materialId);
    void deleteByStudentIdAndMaterialId(Long studentId, Long materialId);
}
