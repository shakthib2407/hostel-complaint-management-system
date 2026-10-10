package com.hostel.complaint.util;

/**
 * Utility class to print and generate seed passwords or hash values.
 */
public class DataSeeder {
    public static void main(String[] args) {
        String adminHash = PasswordUtil.hashPassword("admin123");
        String studentHash = PasswordUtil.hashPassword("student123");
        System.out.println("ADMIN_HASH=" + adminHash);
        System.out.println("STUDENT_HASH=" + studentHash);
        System.out.println("Verification Admin: " + PasswordUtil.verifyPassword("admin123", adminHash));
        System.out.println("Verification Student: " + PasswordUtil.verifyPassword("student123", studentHash));
    }
}
