package com.hostel.complaint.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Enumeration representing the formal lifecycle stages of a hostel complaint.
 * 
 * Implements strict workflow state transition rules:
 * SUBMITTED -> UNDER_REVIEW -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED
 * 
 * Demonstrates OOP Encapsulation and Domain-Driven Design principles.
 */
public enum ComplaintStatus {

    SUBMITTED("Submitted", "badge-submitted", "Complaint registered and queued for initial review."),
    UNDER_REVIEW("Under Review", "badge-review", "Hostel management has inspected and verified the complaint."),
    ASSIGNED("Assigned", "badge-assigned", "Dispatched to the relevant maintenance department or staff."),
    IN_PROGRESS("In Progress", "badge-progress", "Technician or maintenance personnel actively working on resolution."),
    RESOLVED("Resolved", "badge-resolved", "Action completed by maintenance team; awaiting final student/warden confirmation."),
    CLOSED("Closed", "badge-closed", "Complaint successfully addressed and formally closed.");

    private final String displayName;
    private final String badgeCssClass;
    private final String description;

    ComplaintStatus(String displayName, String badgeCssClass, String description) {
        this.displayName = displayName;
        this.badgeCssClass = badgeCssClass;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeCssClass() {
        return badgeCssClass;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Checks if transitioning from this status to targetStatus is valid.
     * Supports standard progression while allowing direct escalation if required.
     */
    public boolean canTransitionTo(ComplaintStatus target) {
        if (target == null || this == target) {
            return false;
        }

        switch (this) {
            case SUBMITTED:
                return target == UNDER_REVIEW || target == ASSIGNED || target == CLOSED;
            case UNDER_REVIEW:
                return target == ASSIGNED || target == IN_PROGRESS || target == RESOLVED || target == CLOSED;
            case ASSIGNED:
                return target == IN_PROGRESS || target == RESOLVED || target == UNDER_REVIEW || target == CLOSED;
            case IN_PROGRESS:
                return target == RESOLVED || target == ASSIGNED || target == CLOSED;
            case RESOLVED:
                return target == CLOSED || target == IN_PROGRESS; // Re-open if student dissents
            case CLOSED:
                return false; // Terminal state
            default:
                return false;
        }
    }

    public static ComplaintStatus fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return SUBMITTED;
        }
        for (ComplaintStatus s : ComplaintStatus.values()) {
            if (s.name().equalsIgnoreCase(text.trim()) || 
                s.displayName.equalsIgnoreCase(text.trim()) ||
                s.name().replace("_", " ").equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return SUBMITTED;
    }
}
