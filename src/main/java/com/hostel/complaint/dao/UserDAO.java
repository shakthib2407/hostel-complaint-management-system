package com.hostel.complaint.dao;

import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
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
 * Concrete implementation of IUserDAO using JDBC PreparedStatements.
 * Demonstrates:
 * - OOP Polymorphism: Instantiates appropriate subclass (Student or Administrator)
 * - Safe parameterized SQL to prevent SQL injection vulnerabilities
 */
public class UserDAO implements IUserDAO {

    @Override
    public User findById(int id) {
        String sql = "SELECT id, name, email, password_hash, role, student_id, room_number, hostel_block, phone_number, created_at " +
                     "FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRowToUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by ID: " + id, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public User findByEmail(String email) {
        if (email == null) return null;
        String sql = "SELECT id, name, email, password_hash, role, student_id, room_number, hostel_block, phone_number, created_at " +
                     "FROM users WHERE LOWER(email) = LOWER(?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email.trim());
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRowToUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by email: " + email, e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public boolean save(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, role, student_id, room_number, hostel_block, phone_number) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole());

            if (user instanceof Student) {
                Student s = (Student) user;
                stmt.setString(5, s.getStudentId());
                stmt.setString(6, s.getRoomNumber());
                stmt.setString(7, s.getHostelBlock());
                stmt.setString(8, s.getPhoneNumber());
            } else {
                stmt.setNull(5, java.sql.Types.VARCHAR);
                stmt.setNull(6, java.sql.Types.VARCHAR);
                stmt.setNull(7, java.sql.Types.VARCHAR);
                stmt.setNull(8, java.sql.Types.VARCHAR);
            }

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Error saving user: " + user.getEmail(), e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    @Override
    public boolean update(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, password_hash = ?, room_number = ?, hostel_block = ?, phone_number = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());

            if (user instanceof Student) {
                Student s = (Student) user;
                stmt.setString(4, s.getRoomNumber());
                stmt.setString(5, s.getHostelBlock());
                stmt.setString(6, s.getPhoneNumber());
            } else {
                stmt.setNull(4, java.sql.Types.VARCHAR);
                stmt.setNull(5, java.sql.Types.VARCHAR);
                stmt.setNull(6, java.sql.Types.VARCHAR);
            }

            stmt.setInt(7, user.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating user: " + user.getId(), e);
        } finally {
            DatabaseConnection.close(conn, stmt);
        }
    }

    @Override
    public List<Student> getAllStudents() {
        String sql = "SELECT id, name, email, password_hash, role, student_id, room_number, hostel_block, phone_number, created_at " +
                     "FROM users WHERE role = 'STUDENT' ORDER BY name ASC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Student> students = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                User u = mapRowToUser(rs);
                if (u instanceof Student) {
                    students.add((Student) u);
                }
            }
            return students;
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching students", e);
        } finally {
            DatabaseConnection.close(conn, stmt, rs);
        }
    }

    /**
     * Polymorphic Factory Method: converts ResultSet row into appropriate subclass.
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        if ("STUDENT".equalsIgnoreCase(role)) {
            Student s = new Student();
            s.setId(rs.getInt("id"));
            s.setName(rs.getString("name"));
            s.setEmail(rs.getString("email"));
            s.setPasswordHash(rs.getString("password_hash"));
            s.setRole("STUDENT");
            s.setStudentId(rs.getString("student_id"));
            s.setRoomNumber(rs.getString("room_number"));
            s.setHostelBlock(rs.getString("hostel_block"));
            s.setPhoneNumber(rs.getString("phone_number"));
            s.setCreatedAt(rs.getTimestamp("created_at"));
            return s;
        } else {
            Administrator a = new Administrator();
            a.setId(rs.getInt("id"));
            a.setName(rs.getString("name"));
            a.setEmail(rs.getString("email"));
            a.setPasswordHash(rs.getString("password_hash"));
            a.setRole("ADMIN");
            a.setDesignation("Hostel Administrator / Warden");
            a.setOfficeLocation(rs.getString("hostel_block"));
            a.setCreatedAt(rs.getTimestamp("created_at"));
            return a;
        }
    }
}
