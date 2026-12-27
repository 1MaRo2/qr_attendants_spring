package com.qr.attendants.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "doctor_materials")
public class DoctorMaterial {
    @EmbeddedId
    private Key id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("doctorId")
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("materialId")
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @PrePersist
    void onCreate() {
        if (assignedAt == null) assignedAt = Instant.now();
    }

    public DoctorMaterial() {}

    public DoctorMaterial(User doctor, Material material) {
        this.doctor = doctor;
        this.material = material;
        this.id = new Key(doctor.getId(), material.getId());
    }

    public Key getId() { return id; }
    public void setId(Key id) { this.id = id; }
    public User getDoctor() { return doctor; }
    public void setDoctor(User doctor) { this.doctor = doctor; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }

    @Embeddable
    public static class Key implements Serializable {
        @Column(name = "doctor_id", nullable = false)
        private Long doctorId;

        @Column(name = "material_id", nullable = false)
        private Long materialId;

        public Key() {}
        public Key(Long doctorId, Long materialId) {
            this.doctorId = doctorId;
            this.materialId = materialId;
        }
        public Long getDoctorId() { return doctorId; }
        public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
        public Long getMaterialId() { return materialId; }
        public void setMaterialId(Long materialId) { this.materialId = materialId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key other)) return false;
            return Objects.equals(doctorId, other.doctorId) && Objects.equals(materialId, other.materialId);
        }
        @Override
        public int hashCode() { return Objects.hash(doctorId, materialId); }
    }
}
