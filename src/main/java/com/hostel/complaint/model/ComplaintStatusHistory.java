package com.hostel.complaint.model;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Domain entity recording status transitions in the complaint lifecycle.
 * Provides transparent tracking for college hostel grievance resolution.
 */
public class ComplaintStatusHistory {

    private int id;
    private int complaintId;
    private String previousStatus;
    private String newStatus;
    private String remarks;
    private Integer updatedBy;
    private String updatedByName;
    private Timestamp createdAt;

    public ComplaintStatusHistory() {
    }

    public ComplaintStatusHistory(int id, int complaintId, String previousStatus, String newStatus,
                                  String remarks, Integer updatedBy, String updatedByName, Timestamp createdAt) {
        this.id = id;
        this.complaintId = complaintId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.remarks = remarks;
        this.updatedBy = updatedBy;
        this.updatedByName = updatedByName;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Integer getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Integer updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getFormattedCreatedAt() {
        if (createdAt == null) return "-";
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(createdAt);
    }
}
