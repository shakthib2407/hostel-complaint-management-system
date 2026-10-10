package com.hostel.complaint.dao;

import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintStatusHistory;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object interface for Complaints and Status History.
 * Demonstrates OOP Abstraction and Separation of Concerns.
 */
public interface IComplaintDAO {

    boolean create(Complaint complaint, Connection conn);

    boolean update(Complaint complaint, Connection conn);

    Complaint findById(int id);

    Complaint findByCode(String complaintCode);

    List<Complaint> findByStudentId(int studentId);

    List<Complaint> findAll(String search, String category, String status, String priority, String sortBy);

    Map<String, Integer> getStatsForStudent(int studentId);

    Map<String, Integer> getGlobalStats();

    Map<String, Integer> getCategoryDistribution();

    Map<String, Integer> getStatusDistribution();

    Map<String, Integer> getMonthlyTrend();

    boolean addStatusHistory(ComplaintStatusHistory history, Connection conn);

    List<ComplaintStatusHistory> getStatusHistory(int complaintId);

    int getNextComplaintSequence();
}
