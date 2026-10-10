package com.hostel.complaint.model;

import java.util.Arrays;
import java.util.List;

/**
 * Standard categories of complaints handled by the Smart Hostel System.
 * Matched directly against the Machine Learning Multinomial Naive Bayes classifier classes.
 */
public enum ComplaintCategory {

    ELECTRICAL("Electrical", "Electrical Maintenance", "fa-bolt"),
    PLUMBING("Plumbing", "Plumbing & Water Works", "fa-faucet"),
    CLEANING("Cleaning", "Housekeeping & Cleaning", "fa-broom"),
    INTERNET("Internet", "IT & Internet Infrastructure", "fa-wifi"),
    FOOD("Food", "Hostel Mess & Catering", "fa-utensils"),
    ROOM_MAINTENANCE("Room Maintenance", "Carpentry & Room Maintenance", "fa-tools"),
    SECURITY("Security", "Campus Security", "fa-shield-alt"),
    OTHER("Other", "General Hostel Office", "fa-question-circle");

    private final String displayName;
    private final String defaultDepartment;
    private final String iconClass;

    ComplaintCategory(String displayName, String defaultDepartment, String iconClass) {
        this.displayName = displayName;
        this.defaultDepartment = defaultDepartment;
        this.iconClass = iconClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDefaultDepartment() {
        return defaultDepartment;
    }

    public String getIconClass() {
        return iconClass;
    }

    public static ComplaintCategory fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return OTHER;
        }
        String clean = text.trim();
        for (ComplaintCategory cat : ComplaintCategory.values()) {
            if (cat.name().equalsIgnoreCase(clean) || 
                cat.displayName.equalsIgnoreCase(clean) ||
                cat.name().replace("_", " ").equalsIgnoreCase(clean)) {
                return cat;
            }
        }
        return OTHER;
    }

    public static List<ComplaintCategory> getAll() {
        return Arrays.asList(values());
    }
}
