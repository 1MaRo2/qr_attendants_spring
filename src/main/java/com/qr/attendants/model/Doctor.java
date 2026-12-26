package com.qr.attendants.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "doctors")
public class Doctor {
    @Id
    private String id;

    @Indexed(unique = true)
    @Field("ID")
    private Integer doctorId;

    @Field("Name")
    private String name;

    @Field("Email")
    private String email;

    @Field("matrials")
    private List<Integer> matrials = new ArrayList<>();

    @Field("Password")
    private String password;

    @Field("Role")
    private Integer role = 3;

    @Field("Subjects")
    private List<String> subjects = new ArrayList<>();

    @Field("LogedIn")
    private Boolean loggedIn = false;

    private Instant createdAt;
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getDoctorId() { return doctorId; }
    public void setDoctorId(Integer doctorId) { this.doctorId = doctorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<Integer> getMatrials() { return matrials; }
    public void setMatrials(List<Integer> matrials) { this.matrials = matrials; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public List<String> getSubjects() { return subjects; }
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }
    public Boolean getLoggedIn() { return loggedIn; }
    public void setLoggedIn(Boolean loggedIn) { this.loggedIn = loggedIn; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
