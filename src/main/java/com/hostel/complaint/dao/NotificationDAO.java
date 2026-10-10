package com.hostel.complaint.dao;

import com.hostel.complaint.model.Notification;
import com.hostel.complaint.util.DatabaseConnection;
import com.hostel.complaint.util.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete implementation of INotificationDAO using JDBC PreparedStatements.
 */
public class NotificationDAO implements INotificationDAO {

    @Override
    public boolean create(Notification n, Connection externalConn) {
        String sql = "INSERT INTO notifications (user_id, complaint_id, message, is_read) VALUES (?, ?, ?, ?)";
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
            stmt.setInt(1, n.getUserId());
            if (n.getComplaintId() != null) {
                stmt.setInt(2, n.getComplaintId());
            } else {
                stmt.setNull(2, java.sql.Types.INTEGER);
            }
            stmt.setString(3, n.getMessage());
            stmt.setBoolean(4, n.isRead());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    n.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Error creating notification for user: " + n.getUserId(), e);
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
            if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
            if (closeConn) DatabaseConnection.close(conn);
        }
    }

    @Override
    public List<Notification> findByUserId(int userId) {
        String sql = "SELECT id, user_id, complaint_id, message, is_read, created_at " +
                     "FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 50";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Notification> list = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Notification n = new Notification();
                n.setId(rs.getInt("id"));
                n.setUserId(rs.getInt("user_id"));
                int cid = rs.getInt("complaint_id");
                if (!rs.wasNull()) {
                    n.setComplaintId(cid);
                }
                n.setMessage(rs.getString("message"));
                n.setRead(rs.getBoolean("is_read"));
                n.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(n);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching notifications for user: " + userId, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public boolean markAsRead(int notificationId, int userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ? AND user_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, notificationId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error marking notification as read: " + notificationId, e);
        } finally {
            DatabaseConnection.close(conn, stmt);
        }
    }

    @Override
    public boolean markAllAsRead(int userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error marking all notifications read for user: " + userId, e);
        } finally {
            DatabaseConnection.close(conn, stmt);
        }
    }

    @Override
    public int getUnreadCount(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            return 0;
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }
}
