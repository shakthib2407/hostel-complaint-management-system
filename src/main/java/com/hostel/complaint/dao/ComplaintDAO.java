package com.hostel.complaint.dao;

import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintPriority;
import com.hostel.complaint.model.ComplaintStatus;
import com.hostel.complaint.model.ComplaintStatusHistory;
import com.hostel.complaint.util.DatabaseConnection;
import com.hostel.complaint.util.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete implementation of IComplaintDAO with robust JDBC PreparedStatements.
 * Encapsulates SQL transactions, relational joins, and statistical aggregations.
 */
public class ComplaintDAO implements IComplaintDAO {

    private static final String BASE_SELECT =
            "SELECT c.id, c.complaint_code, c.student_id, c.title, c.description, " +
            "       c.predicted_category, c.predicted_confidence, c.final_category, " +
            "       c.priority, c.status, c.assigned_department, c.assigned_staff, " +
            "       c.administrator_remarks, c.resolution_details, c.attachment_filename, " +
            "       c.created_at, c.updated_at, c.resolved_at, " +
            "       u.name AS student_name, u.student_id AS student_roll, " +
            "       u.room_number, u.hostel_block, u.email AS student_email, u.phone_number AS student_phone " +
            "FROM complaints c " +
            "JOIN users u ON c.student_id = u.id ";

    @Override
    public boolean create(Complaint c, Connection externalConn) {
        String sql = "INSERT INTO complaints (complaint_code, student_id, title, description, " +
                     "predicted_category, predicted_confidence, final_category, priority, status, " +
                     "assigned_department, assigned_staff, administrator_remarks, resolution_details, attachment_filename) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        boolean closeConn = false;
        Connection conn = externalConn;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            if (conn == null) {
                conn = DatabaseConnection.getConnection();
                closeConn = true;
            }

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, c.getComplaintCode());
            stmt.setInt(2, c.getStudentId());
            stmt.setString(3, c.getTitle());
            stmt.setString(4, c.getDescription());
            stmt.setString(5, c.getPredictedCategory());

            if (c.getPredictedConfidence() != null) {
                stmt.setDouble(6, c.getPredictedConfidence());
            } else {
                stmt.setNull(6, java.sql.Types.DECIMAL);
            }

            stmt.setString(7, c.getFinalCategory());
            stmt.setString(8, c.getPriority().name());
            stmt.setString(9, c.getStatus().name());
            stmt.setString(10, c.getAssignedDepartment());
            stmt.setString(11, c.getAssignedStaff());
            stmt.setString(12, c.getAdministratorRemarks());
            stmt.setString(13, c.getResolutionDetails());
            stmt.setString(14, c.getAttachmentFilename());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    c.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Error creating complaint: " + c.getComplaintCode(), e);
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
            if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
            if (closeConn) DatabaseConnection.close(conn);
        }
    }

    @Override
    public boolean update(Complaint c, Connection externalConn) {
        String sql = "UPDATE complaints SET final_category = ?, priority = ?, status = ?, " +
                     "assigned_department = ?, assigned_staff = ?, administrator_remarks = ?, " +
                     "resolution_details = ?, resolved_at = ? WHERE id = ?";

        boolean closeConn = false;
        Connection conn = externalConn;
        PreparedStatement stmt = null;

        try {
            if (conn == null) {
                conn = DatabaseConnection.getConnection();
                closeConn = true;
            }

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, c.getFinalCategory());
            stmt.setString(2, c.getPriority().name());
            stmt.setString(3, c.getStatus().name());
            stmt.setString(4, c.getAssignedDepartment());
            stmt.setString(5, c.getAssignedStaff());
            stmt.setString(6, c.getAdministratorRemarks());
            stmt.setString(7, c.getResolutionDetails());

            if (c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED) {
                stmt.setTimestamp(8, c.getResolvedAt() != null ? c.getResolvedAt() : new Timestamp(System.currentTimeMillis()));
            } else {
                stmt.setNull(8, java.sql.Types.TIMESTAMP);
            }

            stmt.setInt(9, c.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating complaint ID: " + c.getId(), e);
        } finally {
            if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
            if (closeConn) DatabaseConnection.close(conn);
        }
    }

    @Override
    public Complaint findById(int id) {
        String sql = BASE_SELECT + "WHERE c.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRowToComplaint(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding complaint by ID: " + id, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public Complaint findByCode(String complaintCode) {
        String sql = BASE_SELECT + "WHERE c.complaint_code = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, complaintCode);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRowToComplaint(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding complaint by code: " + complaintCode, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public List<Complaint> findByStudentId(int studentId) {
        String sql = BASE_SELECT + "WHERE c.student_id = ? ORDER BY c.created_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Complaint> list = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapRowToComplaint(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding complaints for student: " + studentId, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public List<Complaint> findAll(String search, String category, String status, String priority, String sortBy) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String q = "%" + search.trim() + "%";
            sql.append("AND (c.complaint_code LIKE ? OR c.title LIKE ? OR u.name LIKE ? OR u.room_number LIKE ? OR u.student_id LIKE ?) ");
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
        }

        if (category != null && !category.trim().isEmpty() && !category.equalsIgnoreCase("ALL")) {
            sql.append("AND c.final_category = ? ");
            params.add(category.trim());
        }

        if (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("ALL")) {
            sql.append("AND c.status = ? ");
            params.add(status.trim());
        }

        if (priority != null && !priority.trim().isEmpty() && !priority.equalsIgnoreCase("ALL")) {
            sql.append("AND c.priority = ? ");
            params.add(priority.trim());
        }

        sql.append("ORDER BY c.created_at DESC");

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Complaint> list = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapRowToComplaint(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error querying complaints with filters", e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public Map<String, Integer> getStatsForStudent(int studentId) {
        String sql = "SELECT " +
                     "  COUNT(*) AS total, " +
                     "  SUM(CASE WHEN status IN ('SUBMITTED', 'UNDER_REVIEW') THEN 1 ELSE 0 END) AS pending, " +
                     "  SUM(CASE WHEN status IN ('ASSIGNED', 'IN_PROGRESS') THEN 1 ELSE 0 END) AS in_progress, " +
                     "  SUM(CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN 1 ELSE 0 END) AS resolved " +
                     "FROM complaints WHERE student_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("pending", 0);
        stats.put("inProgress", 0);
        stats.put("resolved", 0);

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
                stats.put("pending", rs.getInt("pending"));
                stats.put("inProgress", rs.getInt("in_progress"));
                stats.put("resolved", rs.getInt("resolved"));
            }
            return stats;
        } catch (SQLException e) {
            throw new DatabaseException("Error calculating student stats: " + studentId, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public Map<String, Integer> getGlobalStats() {
        String sql = "SELECT " +
                     "  COUNT(*) AS total, " +
                     "  SUM(CASE WHEN status = 'SUBMITTED' THEN 1 ELSE 0 END) AS new_complaints, " +
                     "  SUM(CASE WHEN status IN ('SUBMITTED', 'UNDER_REVIEW') THEN 1 ELSE 0 END) AS pending, " +
                     "  SUM(CASE WHEN status IN ('ASSIGNED', 'IN_PROGRESS') THEN 1 ELSE 0 END) AS in_progress, " +
                     "  SUM(CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN 1 ELSE 0 END) AS resolved, " +
                     "  SUM(CASE WHEN priority = 'URGENT' AND status NOT IN ('RESOLVED', 'CLOSED') THEN 1 ELSE 0 END) AS urgent " +
                     "FROM complaints";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("newComplaints", 0);
        stats.put("pending", 0);
        stats.put("inProgress", 0);
        stats.put("resolved", 0);
        stats.put("urgent", 0);

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
                stats.put("newComplaints", rs.getInt("new_complaints"));
                stats.put("pending", rs.getInt("pending"));
                stats.put("inProgress", rs.getInt("in_progress"));
                stats.put("resolved", rs.getInt("resolved"));
                stats.put("urgent", rs.getInt("urgent"));
            }
            return stats;
        } catch (SQLException e) {
            throw new DatabaseException("Error calculating administrator dashboard stats", e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public Map<String, Integer> getCategoryDistribution() {
        String sql = "SELECT final_category, COUNT(*) AS count FROM complaints GROUP BY final_category ORDER BY count DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Map<String, Integer> dist = new LinkedHashMap<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                dist.put(rs.getString("final_category"), rs.getInt("count"));
            }
            return dist;
        } catch (SQLException e) {
            throw new DatabaseException("Error getting category distribution", e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public Map<String, Integer> getStatusDistribution() {
        String sql = "SELECT status, COUNT(*) AS count FROM complaints GROUP BY status";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Map<String, Integer> dist = new LinkedHashMap<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                dist.put(rs.getString("status"), rs.getInt("count"));
            }
            return dist;
        } catch (SQLException e) {
            throw new DatabaseException("Error getting status distribution", e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public Map<String, Integer> getMonthlyTrend() {
        String sql = "SELECT DATE_FORMAT(created_at, '%b %Y') AS month_label, COUNT(*) AS count " +
                     "FROM complaints GROUP BY month_label, YEAR(created_at), MONTH(created_at) " +
                     "ORDER BY YEAR(created_at) ASC, MONTH(created_at) ASC LIMIT 6";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Map<String, Integer> trend = new LinkedHashMap<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                trend.put(rs.getString("month_label"), rs.getInt("count"));
            }
            return trend;
        } catch (SQLException e) {
            throw new DatabaseException("Error getting monthly complaint trend", e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public boolean addStatusHistory(ComplaintStatusHistory history, Connection externalConn) {
        String sql = "INSERT INTO complaintstatushistory (complaint_id, previous_status, new_status, remarks, updated_by) " +
                     "VALUES (?, ?, ?, ?, ?)";
        boolean closeConn = false;
        Connection conn = externalConn;
        PreparedStatement stmt = null;

        try {
            if (conn == null) {
                conn = DatabaseConnection.getConnection();
                closeConn = true;
            }

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, history.getComplaintId());
            stmt.setString(2, history.getPreviousStatus());
            stmt.setString(3, history.getNewStatus());
            stmt.setString(4, history.getRemarks());

            if (history.getUpdatedBy() != null) {
                stmt.setInt(5, history.getUpdatedBy());
            } else {
                stmt.setNull(5, java.sql.Types.INTEGER);
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error adding complaint status history", e);
        } finally {
            if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
            if (closeConn) DatabaseConnection.close(conn);
        }
    }

    @Override
    public List<ComplaintStatusHistory> getStatusHistory(int complaintId) {
        String sql = "SELECT h.id, h.complaint_id, h.previous_status, h.new_status, h.remarks, " +
                     "       h.updated_by, u.name AS updated_by_name, h.created_at " +
                     "FROM complaintstatushistory h " +
                     "LEFT JOIN users u ON h.updated_by = u.id " +
                     "WHERE h.complaint_id = ? ORDER BY h.created_at ASC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<ComplaintStatusHistory> list = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, complaintId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                ComplaintStatusHistory h = new ComplaintStatusHistory();
                h.setId(rs.getInt("id"));
                h.setComplaintId(rs.getInt("complaint_id"));
                h.setPreviousStatus(rs.getString("previous_status"));
                h.setNewStatus(rs.getString("new_status"));
                h.setRemarks(rs.getString("remarks"));
                int uid = rs.getInt("updated_by");
                if (!rs.wasNull()) {
                    h.setUpdatedBy(uid);
                }
                h.setUpdatedByName(rs.getString("updated_by_name"));
                h.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(h);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching status history for complaint: " + complaintId, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public int getNextComplaintSequence() {
        String sql = "SELECT COUNT(*) + 1 AS next_seq FROM complaints";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("next_seq");
            }
            return 1;
        } catch (SQLException e) {
            return (int) (System.currentTimeMillis() % 10000);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    private Complaint mapRowToComplaint(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setId(rs.getInt("id"));
        c.setComplaintCode(rs.getString("complaint_code"));
        c.setStudentId(rs.getInt("student_id"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setPredictedCategory(rs.getString("predicted_category"));

        double conf = rs.getDouble("predicted_confidence");
        if (!rs.wasNull()) {
            c.setPredictedConfidence(conf);
        }

        c.setFinalCategory(rs.getString("final_category"));
        c.setPriority(ComplaintPriority.fromString(rs.getString("priority")));
        c.setStatus(ComplaintStatus.fromString(rs.getString("status")));
        c.setAssignedDepartment(rs.getString("assigned_department"));
        c.setAssignedStaff(rs.getString("assigned_staff"));
        c.setAdministratorRemarks(rs.getString("administrator_remarks"));
        c.setResolutionDetails(rs.getString("resolution_details"));
        c.setAttachmentFilename(rs.getString("attachment_filename"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        c.setResolvedAt(rs.getTimestamp("resolved_at"));

        // Joined student info
        c.setStudentName(rs.getString("student_name"));
        c.setStudentRollNumber(rs.getString("student_roll"));
        c.setRoomNumber(rs.getString("room_number"));
        c.setHostelBlock(rs.getString("hostel_block"));
        c.setStudentEmail(rs.getString("student_email"));
        c.setStudentPhone(rs.getString("student_phone"));

        return c;
    }
}
