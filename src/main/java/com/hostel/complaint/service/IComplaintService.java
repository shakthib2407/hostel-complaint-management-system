package com.hostel.complaint.service;

import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintPriority;
import com.hostel.complaint.model.ComplaintStatus;
import com.hostel.complaint.model.ComplaintStatusHistory;
import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
import com.hostel.complaint.util.ValidationException;

import java.util.List;
import java.util.Map;

/**
 * Service interface for Complaint lifecycle operations.
 * Demonstrates Abstraction and Business Logic encapsulation.
 */
public interface IComplaintService {

    Complaint submitComplaint(Student student, String title, String description,
                              String userSelectedCategory, String hostelBlock,
                              String roomNumber, String attachmentFilename) throws ValidationException;

    Complaint getComplaintDetails(int complaintId, User currentUser);

    Complaint getComplaintByCode(String code, User currentUser);

    List<Complaint> getStudentComplaints(int studentId);

    Map<String, Integer> getStudentStats(int studentId);

    List<Complaint> getAdminComplaints(String search, String category, String status, String priority, String sortBy);

    Map<String, Integer> getAdminStats();

    Map<String, Integer> getCategoryDistribution();

    Map<String, Integer> getStatusDistribution();

    Map<String, Integer> getMonthlyTrend();

    List<ComplaintStatusHistory> getStatusHistory(int complaintId);

    boolean updateComplaintStatus(int complaintId, ComplaintStatus newStatus, ComplaintPriority newPriority,
                                  String correctedCategory, String department, String staff,
                                  String remarks, String resolutionDetails,
                                  Administrator admin) throws ValidationException;
}
