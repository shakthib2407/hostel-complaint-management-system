package com.hostel.complaint.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * JDBC Connection Manager for MySQL 8.x database connectivity.
 * 
 * Demonstrates:
 * - Resource encapsulation
 * - Configurable database parameters via application.properties
 * - Proper connection closing and transaction rollback support
 */
public class DatabaseConnection {

    private static String dbUrl;
    private static String dbUsername;
    private static String dbPassword;
    private static String dbDriver;
    private static boolean driverLoaded = false;

    static {
        loadConfiguration();
    }

    private static void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream is = DatabaseConnection.class.getResourceAsStream("/application.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (Exception e) {
            System.err.println("Notice: Could not load /application.properties from classpath: " + e.getMessage());
        }

        dbDriver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        dbUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/hostelcomplaintdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8");
        dbUsername = props.getProperty("db.username", "root");
        dbPassword = props.getProperty("db.password", "root");

        // Allow system environment variable overrides
        if (System.getenv("DB_URL") != null) dbUrl = System.getenv("DB_URL");
        if (System.getenv("DB_USERNAME") != null) dbUsername = System.getenv("DB_USERNAME");
        if (System.getenv("DB_PASSWORD") != null) dbPassword = System.getenv("DB_PASSWORD");

        try {
            Class.forName(dbDriver);
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: MySQL JDBC Driver (" + dbDriver + ") not found in classpath. Ensure mysql-connector-j is included in runtime dependencies.");
        }
    }

    /**
     * Obtains a new JDBC connection to the MySQL database.
     * 
     * @return java.sql.Connection instance
     * @throws DatabaseException if connection cannot be established
     */
    public static Connection getConnection() {
        try {
            if (!driverLoaded) {
                Class.forName(dbDriver);
                driverLoaded = true;
            }
            return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("MySQL JDBC Driver class not found: " + dbDriver, e);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to establish connection to MySQL database at " + dbUrl + 
                    ". Please verify MySQL 8.x is running and credentials in application.properties are correct. Error: " + e.getMessage(), e);
        }
    }

    /**
     * Tests if MySQL database is reachable.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Safely closes JDBC resources without throwing checked exceptions.
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignored) {}
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException ignored) {}
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    public static void close(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }

    public static void close(Connection conn) {
        close(conn, null, null);
    }

    /**
     * Safely rolls back transaction on connection.
     */
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                System.err.println("Warning: Failed to rollback transaction: " + e.getMessage());
            }
        }
    }
}
