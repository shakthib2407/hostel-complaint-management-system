package com.hostel.complaint.model;

import java.sql.Timestamp;

/**
 * Concrete class representing a Student resident in the hostel.
 * 
 * Demonstrates:
 * - OOP Inheritance (extends User)
 * - OOP Polymorphism (overrides abstract methods of User)
 * - OOP Encapsulation (private student-specific properties)
 */
public class Student extends User {

    private String studentId;   // College registration/roll number (e.g. STU202601)
    private String roomNumber;  // e.g. 304
    private String hostelBlock; // e.g. Block A
    private String phoneNumber;

    public Student() {
        super();
        setRole("STUDENT");
    }

    public Student(int id, String name, String email, String passwordHash, Timestamp createdAt,
                   String studentId, String roomNumber, String hostelBlock, String phoneNumber) {
        super(id, name, email, passwordHash, "STUDENT", createdAt);
        this.studentId = studentId;
        this.roomNumber = roomNumber;
        this.hostelBlock = hostelBlock;
        this.phoneNumber = phoneNumber;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getHostelBlock() {
        return hostelBlock;
    }

    public void setHostelBlock(String hostelBlock) {
        this.hostelBlock = hostelBlock;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Polymorphism implementation
    @Override
    public String getRoleTitle() {
        return "Hostel Resident / Student";
    }

    @Override
    public boolean canManageComplaints() {
        return false;
    }

    @Override
    public boolean canSubmitComplaints() {
        return true;
    }

    @Override
    public String toString() {
        return "Student{" +
                "name=" + getName() +
                ", studentId='" + studentId + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", hostelBlock='" + hostelBlock + '\'' +
                '}';
    }
}
