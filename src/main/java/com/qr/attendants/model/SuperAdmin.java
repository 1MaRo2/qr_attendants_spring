package com.qr.attendants.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document(collection = "superadmins")
public class SuperAdmin {
    @Id
    private String id;

    @Indexed(unique = true)
    @Field("ID")
    private Integer superAdminId;

    @Field("Name")
    private String name;

    @Indexed(unique = true)
    @Field("Email")
    private String email;

    @Field("Password")
    private String password;

    @Field("Role")
    private Integer role = 1;

    @Field("LogedIn")
    private Boolean loggedIn = false;

    private Instant createdAt;
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getSuperAdminId() { return superAdminId; }
    public void setSuperAdminId(Integer superAdminId) { this.superAdminId = superAdminId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public Boolean getLoggedIn() { return loggedIn; }
    public void setLoggedIn(Boolean loggedIn) { this.loggedIn = loggedIn; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
