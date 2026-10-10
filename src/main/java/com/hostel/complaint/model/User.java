package com.hostel.complaint.model;

import java.sql.Timestamp;

/**
 * Abstract Base Class for system users.
 * 
 * Demonstrates Core OOP Principles:
 * 1. Abstraction: Defines general contract and attributes common to all users.
 * 2. Encapsulation: Private members with controlled getters and setters.
 * 3. Inheritance Base: Subclasses {@link Student} and {@link Administrator} extend this class.
 * 4. Polymorphism: Abstract methods overridden differently based on the user's role.
 */
public abstract class User {

    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private String role; // "STUDENT" or "ADMIN"
    private Timestamp createdAt;

    public User() {
    }

    public User(int id, String name, String email, String passwordHash, String role, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Encapsulation: Getter and Setter methods
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // Polymorphic operations to be implemented by Student and Administrator
    public abstract String getRoleTitle();
    public abstract boolean canManageComplaints();
    public abstract boolean canSubmitComplaints();

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
