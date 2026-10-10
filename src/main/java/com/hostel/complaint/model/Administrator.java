package com.hostel.complaint.model;

import java.sql.Timestamp;

/**
 * Concrete class representing a Hostel Administrator / Warden / Management Staff.
 * 
 * Demonstrates:
 * - OOP Inheritance (extends User)
 * - OOP Polymorphism (overrides abstract methods of User)
 * - OOP Encapsulation (private admin-specific properties)
 */
public class Administrator extends User {

    private String designation;
    private String officeLocation;

    public Administrator() {
        super();
        setRole("ADMIN");
    }

    public Administrator(int id, String name, String email, String passwordHash, Timestamp createdAt,
                         String designation, String officeLocation) {
        super(id, name, email, passwordHash, "ADMIN", createdAt);
        this.designation = designation;
        this.officeLocation = officeLocation;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getOfficeLocation() {
        return officeLocation;
    }

    public void setOfficeLocation(String officeLocation) {
        this.officeLocation = officeLocation;
    }

    // Polymorphism implementation
    @Override
    public String getRoleTitle() {
        return designation != null ? designation : "Hostel Administrator";
    }

    @Override
    public boolean canManageComplaints() {
        return true;
    }

    @Override
    public boolean canSubmitComplaints() {
        return false;
    }

    @Override
    public String toString() {
        return "Administrator{" +
                "name=" + getName() +
                ", designation='" + designation + '\'' +
                ", officeLocation='" + officeLocation + '\'' +
                '}';
    }
}
