package com.qr.attendants.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "topics", uniqueConstraints = @UniqueConstraint(name = "uk_topic_name_material", columnNames = {"name", "material_id"}))
public class Topic {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Legacy "ID" field (string counter from the original app). */
    @Column(name = "topic_code")
    private String topicCode;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "qr", nullable = false)
    private String qr;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    /** Safe for JSON serialization outside a transaction. */
    public String getMatRef() {
        return material == null ? null : String.valueOf(material.getId());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTopicCode() { return topicCode; }
    public void setTopicCode(String topicCode) { this.topicCode = topicCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getQr() { return qr; }
    public void setQr(String qr) { this.qr = qr; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
