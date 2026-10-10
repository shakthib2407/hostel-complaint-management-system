package com.hostel.complaint.model;

/**
 * Enumeration representing complaint priority levels.
 * Demonstrates OOP Type Safety and Encapsulation.
 */
public enum ComplaintPriority {

    LOW("Low", "badge-priority-low"),
    MEDIUM("Medium", "badge-priority-medium"),
    HIGH("High", "badge-priority-high"),
    URGENT("Urgent", "badge-priority-urgent");

    private final String displayName;
    private final String badgeCssClass;

    ComplaintPriority(String displayName, String badgeCssClass) {
        this.displayName = displayName;
        this.badgeCssClass = badgeCssClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeCssClass() {
        return badgeCssClass;
    }

    public static ComplaintPriority fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return MEDIUM;
        }
        for (ComplaintPriority p : ComplaintPriority.values()) {
            if (p.name().equalsIgnoreCase(text.trim()) || p.displayName.equalsIgnoreCase(text.trim())) {
                return p;
            }
        }
        return MEDIUM;
    }
}
