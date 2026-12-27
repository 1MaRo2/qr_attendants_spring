package com.qr.attendants.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "student_materials")
public class StudentMaterial {
    @EmbeddedId
    private Key id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("studentId")
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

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

    public StudentMaterial() {}

    public StudentMaterial(User student, Material material) {
        this.student = student;
        this.material = material;
        this.id = new Key(student.getId(), material.getId());
    }

    public Key getId() { return id; }
    public void setId(Key id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }

    @Embeddable
    public static class Key implements Serializable {
        @Column(name = "student_id", nullable = false)
        private Long studentId;

        @Column(name = "material_id", nullable = false)
        private Long materialId;

        public Key() {}
        public Key(Long studentId, Long materialId) {
            this.studentId = studentId;
            this.materialId = materialId;
        }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public Long getMaterialId() { return materialId; }
        public void setMaterialId(Long materialId) { this.materialId = materialId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key other)) return false;
            return Objects.equals(studentId, other.studentId) && Objects.equals(materialId, other.materialId);
        }
        @Override
        public int hashCode() { return Objects.hash(studentId, materialId); }
    }
}
