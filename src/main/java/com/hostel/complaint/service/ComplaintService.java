package com.hostel.complaint.service;

import com.hostel.complaint.dao.ComplaintDAO;
import com.hostel.complaint.dao.IComplaintDAO;
import com.hostel.complaint.dao.INotificationDAO;
import com.hostel.complaint.dao.NotificationDAO;
import com.hostel.complaint.ml.ClassificationResult;
import com.hostel.complaint.ml.MultinomialNaiveBayesClassifier;
import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintCategory;
import com.hostel.complaint.model.ComplaintPriority;
import com.hostel.complaint.model.ComplaintStatus;
import com.hostel.complaint.model.ComplaintStatusHistory;
import com.hostel.complaint.model.Notification;
import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
import com.hostel.complaint.util.DatabaseConnection;
import com.hostel.complaint.util.DatabaseException;
import com.hostel.complaint.util.UnauthorizedAccessException;
import com.hostel.complaint.util.ValidationException;
import com.hostel.complaint.util.ValidationUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Year;
import java.util.List;
import java.util.Map;

/**
 * Concrete implementation of IComplaintService.
 * Coordinates database transactions, Naive Bayes text classification,
 * access control enforcement, and in-app student notifications.
 * 
 * Demonstrates:
 * - OOP Abstraction and High-Cohesion Business Service Architecture
 * - Strict Transaction Management (commit and rollback)
 * - Machine Learning direct workflow integration
 */
public class ComplaintService implements IComplaintService {

    private final IComplaintDAO complaintDAO;
    private final INotificationDAO notificationDAO;
    private final MultinomialNaiveBayesClassifier classifier;

    public ComplaintService() {
        this(new ComplaintDAO(), new NotificationDAO(), MultinomialNaiveBayesClassifier.getInstance());
    }

    public ComplaintService(IComplaintDAO complaintDAO, INotificationDAO notificationDAO,
                            MultinomialNaiveBayesClassifier classifier) {
        this.complaintDAO = complaintDAO;
        this.notificationDAO = notificationDAO;
        this.classifier = classifier;
    }

    @Override
    public Complaint submitComplaint(Student student, String title, String description,
                                     String userSelectedCategory, String hostelBlock,
                                     String roomNumber, String attachmentFilename) throws ValidationException {
        if (student == null) {
            throw new ValidationException("Authentication required to submit complaint.");
        }

        ValidationUtil.validateLength(title, "Complaint title", 5, 200);
        ValidationUtil.validateLength(description, "Complaint description", 10, 2000);

        String cleanTitle = ValidationUtil.sanitize(title);
        String cleanDescription = ValidationUtil.sanitize(description);

        // --- Step 1: Java Multinomial Naive Bayes Classification ---
        String fullText = cleanTitle + " " + cleanDescription;
        ClassificationResult mlResult = classifier.predict(fullText);
        String predictedCat = mlResult.getCategory();
        double predictedConf = mlResult.getConfidence();

        // Determine final category (auto-assign if student selected Auto/empty, else keep student choice)
        String finalCat;
        if (userSelectedCategory == null || userSelectedCategory.trim().isEmpty() ||
            "AUTO".equalsIgnoreCase(userSelectedCategory) || "AUTO_DETECT".equalsIgnoreCase(userSelectedCategory)) {
            finalCat = predictedCat;
        } else {
            finalCat = userSelectedCategory.trim();
        }

        // Map default department according to final category
        ComplaintCategory catEnum = ComplaintCategory.fromString(finalCat);
        String defaultDept = catEnum.getDefaultDepartment();

        // Priority heuristics: detect urgent hazard keywords
        ComplaintPriority priority = ComplaintPriority.MEDIUM;
        String lowerText = fullText.toLowerCase();
        if (lowerText.contains("spark") || lowerText.contains("fire") || lowerText.contains("smoke") ||
            lowerText.contains("electric shock") || lowerText.contains("flooding") || lowerText.contains("intruder")) {
            priority = ComplaintPriority.URGENT;
        } else if (lowerText.contains("cracked") || lowerText.contains("leak") || lowerText.contains("slow")) {
            priority = ComplaintPriority.MEDIUM;
        }

        // Generate unique complaint code: HMC-YYYY-XXXX
        int currentYear = Year.now().getValue();
        int seq = complaintDAO.getNextComplaintSequence();
        String complaintCode = String.format("HMC-%d-%04d", currentYear, seq);

        Complaint c = new Complaint();
        c.setComplaintCode(complaintCode);
        c.setStudentId(student.getId());
        c.setTitle(cleanTitle);
        c.setDescription(cleanDescription);
        c.setPredictedCategory(predictedCat);
        c.setPredictedConfidence(predictedConf);
        c.setFinalCategory(finalCat);
        c.setPriority(priority);
        c.setStatus(ComplaintStatus.SUBMITTED);
        c.setAssignedDepartment(defaultDept);
        c.setAttachmentFilename(attachmentFilename);

        // --- Step 2: Atomic Database Transaction ---
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Insert complaint
            boolean created = complaintDAO.create(c, conn);
            if (!created) {
                throw new DatabaseException("Failed to persist complaint into database.");
            }

            // 2. Insert initial status history
            ComplaintStatusHistory history = new ComplaintStatusHistory();
            history.setComplaintId(c.getId());
            history.setPreviousStatus(null);
            history.setNewStatus(ComplaintStatus.SUBMITTED.name());
            history.setRemarks("Complaint registered by resident student with AI category prediction: " + predictedCat +
                    " (" + String.format("%.1f%%", predictedConf * 100) + " confidence).");
            history.setUpdatedBy(student.getId());
            complaintDAO.addStatusHistory(history, conn);

            // 3. Insert in-app confirmation notification for student
            Notification notif = new Notification();
            notif.setUserId(student.getId());
            notif.setComplaintId(c.getId());
            notif.setMessage("Complaint " + complaintCode + " submitted successfully. Category: " + finalCat +
                    ". Our team will review it shortly.");
            notif.setRead(false);
            notificationDAO.create(notif, conn);

            conn.commit(); // Commit transaction
            return c;
        } catch (SQLException e) {
            DatabaseConnection.rollback(conn);
            throw new DatabaseException("Transaction failed during complaint submission: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DatabaseConnection.close(conn);
            }
        }
    }

    @Override
    public Complaint getComplaintDetails(int complaintId, User currentUser) {
        Complaint complaint = complaintDAO.findById(complaintId);
        if (complaint == null) {
            return null;
        }

        // Security Authorization Check:
        // If current user is a Student, enforce ownership restriction
        if (currentUser instanceof Student) {
            if (complaint.getStudentId() != currentUser.getId()) {
                throw new UnauthorizedAccessException("Access denied. Students are only permitted to view their own complaints.");
            }
        }

        return complaint;
    }

    @Override
    public Complaint getComplaintByCode(String code, User currentUser) {
        Complaint complaint = complaintDAO.findByCode(code);
        if (complaint == null) {
            return null;
        }

        if (currentUser instanceof Student) {
            if (complaint.getStudentId() != currentUser.getId()) {
                throw new UnauthorizedAccessException("Access denied. Students are only permitted to view their own complaints.");
            }
        }

        return complaint;
    }

    @Override
    public List<Complaint> getStudentComplaints(int studentId) {
        return complaintDAO.findByStudentId(studentId);
    }

    @Override
    public Map<String, Integer> getStudentStats(int studentId) {
        return complaintDAO.getStatsForStudent(studentId);
    }

    @Override
    public List<Complaint> getAdminComplaints(String search, String category, String status, String priority, String sortBy) {
        return complaintDAO.findAll(search, category, status, priority, sortBy);
    }

    @Override
    public Map<String, Integer> getAdminStats() {
        return complaintDAO.getGlobalStats();
    }

    @Override
    public Map<String, Integer> getCategoryDistribution() {
        return complaintDAO.getCategoryDistribution();
    }

    @Override
    public Map<String, Integer> getStatusDistribution() {
        return complaintDAO.getStatusDistribution();
    }

    @Override
    public Map<String, Integer> getMonthlyTrend() {
        return complaintDAO.getMonthlyTrend();
    }

    @Override
    public List<ComplaintStatusHistory> getStatusHistory(int complaintId) {
        return complaintDAO.getStatusHistory(complaintId);
    }

    @Override
    public boolean updateComplaintStatus(int complaintId, ComplaintStatus newStatus, ComplaintPriority newPriority,
                                         String correctedCategory, String department, String staff,
                                         String remarks, String resolutionDetails,
                                         Administrator admin) throws ValidationException {
        if (admin == null) {
            throw new ValidationException("Administrator authentication required.");
        }

        Complaint complaint = complaintDAO.findById(complaintId);
        if (complaint == null) {
            throw new ValidationException("Complaint with ID " + complaintId + " does not exist.");
        }

        ComplaintStatus oldStatus = complaint.getStatus();

        // Update fields
        if (newStatus != null) {
            complaint.setStatus(newStatus);
            if (newStatus == ComplaintStatus.RESOLVED || newStatus == ComplaintStatus.CLOSED) {
                complaint.setResolvedAt(new Timestamp(System.currentTimeMillis()));
            }
        }
        if (newPriority != null) {
            complaint.setPriority(newPriority);
        }
        if (correctedCategory != null && !correctedCategory.trim().isEmpty()) {
            complaint.setFinalCategory(correctedCategory.trim());
        }
        if (department != null && !department.trim().isEmpty()) {
            complaint.setAssignedDepartment(department.trim());
        }
        if (staff != null) {
            complaint.setAssignedStaff(staff.trim());
        }
        if (remarks != null) {
            complaint.setAdministratorRemarks(ValidationUtil.sanitize(remarks));
        }
        if (resolutionDetails != null && !resolutionDetails.trim().isEmpty()) {
            complaint.setResolutionDetails(ValidationUtil.sanitize(resolutionDetails));
        }

        // --- Atomic Database Transaction ---
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Update complaint record
            boolean updated = complaintDAO.update(complaint, conn);
            if (!updated) {
                throw new DatabaseException("Failed to update complaint in database.");
            }

            // 2. Insert audit status history
            ComplaintStatusHistory history = new ComplaintStatusHistory();
            history.setComplaintId(complaintId);
            history.setPreviousStatus(oldStatus != null ? oldStatus.name() : null);
            history.setNewStatus(complaint.getStatus().name());
            history.setRemarks(remarks != null && !remarks.trim().isEmpty() ? remarks : "Status updated by admin.");
            history.setUpdatedBy(admin.getId());
            complaintDAO.addStatusHistory(history, conn);

            // 3. Trigger student notification
            Notification notif = new Notification();
            notif.setUserId(complaint.getStudentId());
            notif.setComplaintId(complaintId);
            String message = "Your complaint " + complaint.getComplaintCode() + " status updated to " +
                    complaint.getStatus().getDisplayName() + ".";
            if (remarks != null && !remarks.trim().isEmpty()) {
                message += " Remarks: " + remarks;
            }
            if (resolutionDetails != null && !resolutionDetails.trim().isEmpty()) {
                message += " Resolution: " + resolutionDetails;
            }
            notif.setMessage(message);
            notif.setRead(false);
            notificationDAO.create(notif, conn);

            conn.commit();
            return true;
        } catch (SQLException e) {
            DatabaseConnection.rollback(conn);
            throw new DatabaseException("Transaction failed while updating complaint status: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DatabaseConnection.close(conn);
            }
        }
    }
}
