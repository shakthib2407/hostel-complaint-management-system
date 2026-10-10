package com.hostel.complaint.model;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Domain model representing a Hostel Complaint.
 * 
 * Demonstrates:
 * - OOP Encapsulation with private fields and validated accessors.
 * - Integration of Machine Learning predictions and administrative lifecycle tracking.
 */
public class Complaint {

    private int id;
    private String complaintCode;
    private int studentId;
    
    // Auxiliary display fields (from join on users table)
    private String studentName;
    private String studentRollNumber;
    private String roomNumber;
    private String hostelBlock;
    private String studentEmail;
    private String studentPhone;

    private String title;
    private String description;
    
    // Machine Learning Classification properties
    private String predictedCategory;
    private Double predictedConfidence; // Posterior probability from Naive Bayes
    private String finalCategory;       // Admin confirmed / override category

    private ComplaintPriority priority = ComplaintPriority.MEDIUM;
    private ComplaintStatus status = ComplaintStatus.SUBMITTED;

    private String assignedDepartment;
    private String assignedStaff;
    private String administratorRemarks;
    private String resolutionDetails;
    private String attachmentFilename;

    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp resolvedAt;

    public Complaint() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getComplaintCode() {
        return complaintCode;
    }

    public void setComplaintCode(String complaintCode) {
        this.complaintCode = complaintCode;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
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

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getStudentPhone() {
        return studentPhone;
    }

    public void setStudentPhone(String studentPhone) {
        this.studentPhone = studentPhone;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPredictedCategory() {
        return predictedCategory;
    }

    public void setPredictedCategory(String predictedCategory) {
        this.predictedCategory = predictedCategory;
    }

    public Double getPredictedConfidence() {
        return predictedConfidence;
    }

    public void setPredictedConfidence(Double predictedConfidence) {
        this.predictedConfidence = predictedConfidence;
    }

    public String getFormattedConfidence() {
        if (predictedConfidence == null) {
            return "N/A";
        }
        return String.format("%.1f%%", predictedConfidence * 100);
    }

    public String getFinalCategory() {
        return finalCategory;
    }

    public void setFinalCategory(String finalCategory) {
        this.finalCategory = finalCategory;
    }

    public ComplaintPriority getPriority() {
        return priority;
    }

    public void setPriority(ComplaintPriority priority) {
        this.priority = priority != null ? priority : ComplaintPriority.MEDIUM;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status != null ? status : ComplaintStatus.SUBMITTED;
    }

    public String getAssignedDepartment() {
        return assignedDepartment;
    }

    public void setAssignedDepartment(String assignedDepartment) {
        this.assignedDepartment = assignedDepartment;
    }

    public String getAssignedStaff() {
        return assignedStaff;
    }

    public void setAssignedStaff(String assignedStaff) {
        this.assignedStaff = assignedStaff;
    }

    public String getAdministratorRemarks() {
        return administratorRemarks;
    }

    public void setAdministratorRemarks(String administratorRemarks) {
        this.administratorRemarks = administratorRemarks;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }

    public String getAttachmentFilename() {
        return attachmentFilename;
    }

    public void setAttachmentFilename(String attachmentFilename) {
        this.attachmentFilename = attachmentFilename;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Timestamp getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Timestamp resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getFormattedCreatedAt() {
        if (createdAt == null) return "-";
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(createdAt);
    }

    public String getFormattedUpdatedAt() {
        if (updatedAt == null) return "-";
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(updatedAt);
    }

    public String getFormattedResolvedAt() {
        if (resolvedAt == null) return "-";
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(resolvedAt);
    }
}
