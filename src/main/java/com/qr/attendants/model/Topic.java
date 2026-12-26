package com.qr.attendants.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document(collection = "topics")
public class Topic {
    @Id
    private String id;

    @Field("ID")
    private String topicId;

    @Field("Name")
    private String name;

    @Field("QR")
    private String qr;

    @Field("Mat_ref")
    private String matRef;

    private Instant createdAt;
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTopicId() { return topicId; }
    public void setTopicId(String topicId) { this.topicId = topicId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getQr() { return qr; }
    public void setQr(String qr) { this.qr = qr; }
    public String getMatRef() { return matRef; }
    public void setMatRef(String matRef) { this.matRef = matRef; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
