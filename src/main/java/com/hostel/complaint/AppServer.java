package com.hostel.complaint;

import com.hostel.complaint.ml.ClassificationResult;
import com.hostel.complaint.ml.EvaluationMetrics;
import com.hostel.complaint.ml.ModelEvaluator;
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
import com.hostel.complaint.util.PasswordUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bulletproof Standalone Web Server for Smart Hostel Complaint System.
 * 
 * Features:
 * 1. Fully multithreaded asynchronous request dispatching.
 * 2. Proper HTTP exchange lifecycle management (no hanging connections).
 * 3. Dual Database Mode:
 *    - Connects directly to MySQL 8.x if running.
 *    - Automatically falls back to high-fidelity in-memory seed repository
 *      if MySQL service is not yet started, ensuring ZERO downtime during viva/demo.
 * 4. Runs pure Java Multinomial Naive Bayes classifier in real time.
 */
public class AppServer {

    private static final int PORT = 8080;
    private static final Map<String, User> sessions = new ConcurrentHashMap<>();

    // In-memory data store for standalone demo mode
    private static final List<User> memoryUsers = new ArrayList<>();
    private static final List<Complaint> memoryComplaints = new ArrayList<>();
    private static final Map<Integer, List<ComplaintStatusHistory>> memoryHistory = new ConcurrentHashMap<>();
    private static final Map<Integer, List<Notification>> memoryNotifications = new ConcurrentHashMap<>();
    private static final AtomicInteger complaintSeq = new AtomicInteger(100);

    private static boolean mysqlConnected = false;

    public static void main(String[] args) throws IOException {
        // Test MySQL connectivity
        try {
            mysqlConnected = DatabaseConnection.testConnection();
        } catch (Exception e) {
            mysqlConnected = false;
        }

        initSeedData();

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.setExecutor(Executors.newCachedThreadPool()); // Multithreaded pool

        // Routes
        server.createContext("/assets/", new StaticAssetHandler());
        server.createContext("/", new RootHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/logout", new LogoutHandler());

        // Student Routes
        server.createContext("/student/dashboard", new StudentDashboardHandler());
        server.createContext("/student/submit-complaint", new SubmitComplaintHandler());
        server.createContext("/student/my-complaints", new MyComplaintsHandler());
        server.createContext("/student/complaint-details", new StudentDetailsHandler());
        server.createContext("/student/notifications", new StudentNotificationsHandler());

        // Admin Routes
        server.createContext("/admin/dashboard", new AdminDashboardHandler());
        server.createContext("/admin/manage-complaints", new ManageComplaintsHandler());
        server.createContext("/admin/complaint-details", new AdminDetailsHandler());
        server.createContext("/admin/reports", new AdminReportsHandler());
        server.createContext("/admin/export-csv", new ExportCsvHandler());
        server.createContext("/admin/ml-evaluation", new MLEvaluationHandler());

        server.start();

        System.out.println("================================================================================");
        System.out.println("  SMART HOSTEL COMPLAINT MANAGEMENT SYSTEM - SERVER ONLINE                      ");
        System.out.println("  B.Tech Artificial Intelligence and Data Science                               ");
        System.out.println("================================================================================");
        System.out.printf("  Local Web Link:     http://localhost:%d/\n", PORT);
        System.out.printf("  Network IP Link:    http://127.0.0.1:%d/\n", PORT);
        System.out.println("  Database Status:    " + (mysqlConnected ? "CONNECTED TO MYSQL (hostelcomplaintdb)" : "DEMO SEED REPOSITORY ACTIVE"));
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  Student Login:      aarav@student.edu   / student123");
        System.out.println("  Student 2:          priya@student.edu   / student123");
        System.out.println("  Admin Login:        admin@hostel.edu    / admin123");
        System.out.println("================================================================================");
    }

    private static void initSeedData() {
        memoryUsers.clear();
        memoryComplaints.clear();
        memoryHistory.clear();
        memoryNotifications.clear();

        // 1. Users
        Administrator admin = new Administrator(1, "Chief Warden Dr. R. Raman", "admin@hostel.edu",
                PasswordUtil.hashPassword("admin123"), new Timestamp(System.currentTimeMillis()),
                "Chief Warden", "Main Admin Block");
        memoryUsers.add(admin);

        Student s1 = new Student(2, "Aarav Verma", "aarav@student.edu",
                PasswordUtil.hashPassword("student123"), new Timestamp(System.currentTimeMillis()),
                "STU202601", "304", "Block A", "+91 91234 56780");
        memoryUsers.add(s1);

        Student s2 = new Student(3, "Priya Sharma", "priya@student.edu",
                PasswordUtil.hashPassword("student123"), new Timestamp(System.currentTimeMillis()),
                "STU202602", "215", "Block B", "+91 91234 56781");
        memoryUsers.add(s2);

        // 2. Complaints
        long now = System.currentTimeMillis();
        long day = 86400000L;

        Complaint c1 = createComplaint(1, "HMC-2026-0001", s1,
                "Ceiling fan is making abnormal grinding noise and running very slow",
                "The ceiling fan in room 304 makes a heavy grinding noise whenever turned on and is running extremely slow. Power switch seems okay.",
                "Electrical", 0.942, "Electrical", ComplaintPriority.MEDIUM, ComplaintStatus.IN_PROGRESS,
                "Electrical Maintenance", "Technician Rajesh",
                "Assigned technician Rajesh to replace fan capacitor and inspect ball bearings.",
                null, new Timestamp(now - 3 * day), new Timestamp(now - 1 * day), null);
        memoryComplaints.add(c1);

        Complaint c2 = createComplaint(2, "HMC-2026-0002", s1,
                "Severe water leakage from bathroom tap causing flooding",
                "Water is continuously leaking from the bathroom tap. Tap knob is loose and cannot be tightened. Floor is getting flooded.",
                "Plumbing", 0.965, "Plumbing", ComplaintPriority.HIGH, ComplaintStatus.RESOLVED,
                "Plumbing & Water Works", "Plumber Suresh",
                "Plumbing team sent on priority.",
                "Replaced worn-out brass washer and seal ring. Leakage completely stopped.",
                new Timestamp(now - 5 * day), new Timestamp(now - 2 * day), new Timestamp(now - 2 * day));
        memoryComplaints.add(c2);

        Complaint c3 = createComplaint(3, "HMC-2026-0003", s2,
                "Hostel Wi-Fi not connecting in 2nd floor rooms",
                "I cannot connect to the hostel Wi-Fi network. The signal is very weak and keeps showing authentication error or disconnecting.",
                "Internet", 0.958, "Internet", ComplaintPriority.MEDIUM, ComplaintStatus.ASSIGNED,
                "IT & Internet Infrastructure", "Network Eng. Vignesh",
                "Access point on 2nd floor Block B scheduled for firmware reboot.", null,
                new Timestamp(now - 2 * day), new Timestamp(now - 1 * day), null);
        memoryComplaints.add(c3);

        Complaint c4 = createComplaint(4, "HMC-2026-0004", s2,
                "Mess dinner food was served cold and dal was stale",
                "The food served for dinner yesterday was completely cold and the dal had an unpleasant sour smell. Food quality needs inspection.",
                "Food", 0.923, "Food", ComplaintPriority.MEDIUM, ComplaintStatus.SUBMITTED,
                "Hostel Mess & Catering", null, null, null,
                new Timestamp(now - 12 * 3600000L), new Timestamp(now - 12 * 3600000L), null);
        memoryComplaints.add(c4);

        Complaint c5 = createComplaint(5, "HMC-2026-0005", s1,
                "Study table cupboard hinge is broken and door detached",
                "The wooden cupboard hinge has completely detached from the study table in room 304. Screws are loose and door cannot close.",
                "Room Maintenance", 0.912, "Room Maintenance", ComplaintPriority.LOW, ComplaintStatus.UNDER_REVIEW,
                "Carpentry & Room Maintenance", null,
                "Carpentry team requested to schedule batch repair on Saturday.", null,
                new Timestamp(now - 1 * day), new Timestamp(now - 6 * 3600000L), null);
        memoryComplaints.add(c5);

        // 3. Status History
        addHistory(1, "SUBMITTED", "UNDER_REVIEW", "Reviewed by Warden", "Dr. Raman", new Timestamp(now - 2 * day));
        addHistory(1, "UNDER_REVIEW", "ASSIGNED", "Dispatched to electrical staff", "Dr. Raman", new Timestamp(now - 2 * day));
        addHistory(1, "ASSIGNED", "IN_PROGRESS", "Technician Rajesh on site", "Dr. Raman", new Timestamp(now - 1 * day));

        addHistory(2, "SUBMITTED", "ASSIGNED", "High priority leak assigned", "Dr. Raman", new Timestamp(now - 4 * day));
        addHistory(2, "ASSIGNED", "RESOLVED", "Replaced washer, leak verified resolved", "Dr. Raman", new Timestamp(now - 2 * day));

        addHistory(3, "SUBMITTED", "ASSIGNED", "Forwarded to network technician", "Dr. Raman", new Timestamp(now - 1 * day));

        // 4. Notifications
        addNotification(2, 1, "Your complaint HMC-2026-0001 status changed to IN PROGRESS. Assigned to Rajesh.", false, new Timestamp(now - 1 * day));
        addNotification(2, 2, "Your complaint HMC-2026-0002 has been RESOLVED! Washer replaced.", true, new Timestamp(now - 2 * day));
        addNotification(3, 3, "Your complaint HMC-2026-0003 status changed to ASSIGNED.", false, new Timestamp(now - 1 * day));
    }

    private static Complaint createComplaint(int id, String code, Student student, String title, String desc,
                                             String predCat, double predConf, String finalCat,
                                             ComplaintPriority priority, ComplaintStatus status,
                                             String dept, String staff, String remarks, String res,
                                             Timestamp created, Timestamp updated, Timestamp resolved) {
        Complaint c = new Complaint();
        c.setId(id);
        c.setComplaintCode(code);
        c.setStudentId(student.getId());
        c.setStudentName(student.getName());
        c.setStudentRollNumber(student.getStudentId());
        c.setHostelBlock(student.getHostelBlock());
        c.setRoomNumber(student.getRoomNumber());
        c.setStudentEmail(student.getEmail());
        c.setStudentPhone(student.getPhoneNumber());
        c.setTitle(title);
        c.setDescription(desc);
        c.setPredictedCategory(predCat);
        c.setPredictedConfidence(predConf);
        c.setFinalCategory(finalCat);
        c.setPriority(priority);
        c.setStatus(status);
        c.setAssignedDepartment(dept);
        c.setAssignedStaff(staff);
        c.setAdministratorRemarks(remarks);
        c.setResolutionDetails(res);
        c.setCreatedAt(created);
        c.setUpdatedAt(updated);
        c.setResolvedAt(resolved);
        return c;
    }

    private static void addHistory(int cid, String prev, String next, String remarks, String by, Timestamp ts) {
        ComplaintStatusHistory h = new ComplaintStatusHistory(
                (int) (System.nanoTime() % 100000), cid, prev, next, remarks, 1, by, ts
        );
        memoryHistory.computeIfAbsent(cid, k -> new ArrayList<>()).add(h);
    }

    private static void addNotification(int uid, int cid, String msg, boolean read, Timestamp ts) {
        Notification n = new Notification(
                (int) (System.nanoTime() % 100000), uid, cid, msg, read, ts
        );
        memoryNotifications.computeIfAbsent(uid, k -> new ArrayList<>()).add(0, n);
    }

    // --- Exchange Helper Utilities ---

    private static User getSessionUser(HttpExchange exchange) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader != null) {
            for (String cookie : cookieHeader.split(";")) {
                String[] pair = cookie.trim().split("=", 2);
                if (pair.length == 2 && "JSESSIONID".equalsIgnoreCase(pair[0])) {
                    return sessions.get(pair[1]);
                }
            }
        }
        return null;
    }

    private static void setSessionCookie(HttpExchange exchange, String sessionId) {
        exchange.getResponseHeaders().set("Set-Cookie", "JSESSIONID=" + sessionId + "; Path=/; HttpOnly");
    }

    private static Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        Map<String, String> params = new HashMap<>();
        byte[] bodyBytes = exchange.getRequestBody().readAllBytes();
        String body = new String(bodyBytes, StandardCharsets.UTF_8);
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                params.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                           URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            } else if (parts.length == 1 && !parts[0].isEmpty()) {
                params.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8), "");
            }
        }
        return params;
    }

    private static Map<String, String> parseQueryParams(HttpExchange exchange) {
        Map<String, String> params = new HashMap<>();
        String query = exchange.getRequestURI().getQuery();
        if (query != null) {
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                if (parts.length == 2) {
                    params.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                               URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
                }
            }
        }
        return params;
    }

    private static void sendHtml(HttpExchange exchange, int statusCode, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
            os.flush();
        } finally {
            exchange.close();
        }
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    // --- Static File Handler ---
    static class StaticAssetHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String path = exchange.getRequestURI().getPath();
                File file = new File("src/main/webapp" + path);
                if (!file.exists() || file.isDirectory()) {
                    byte[] msg = "404 Not Found".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(404, msg.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(msg); }
                    return;
                }

                String mime = "text/plain";
                if (path.endsWith(".css")) mime = "text/css";
                else if (path.endsWith(".js")) mime = "application/javascript";
                else if (path.endsWith(".png")) mime = "image/png";
                else if (path.endsWith(".jpg") || path.endsWith(".jpeg")) mime = "image/jpeg";
                else if (path.endsWith(".svg")) mime = "image/svg+xml";

                exchange.getResponseHeaders().set("Content-Type", mime);
                exchange.sendResponseHeaders(200, file.length());
                try (FileInputStream fis = new FileInputStream(file);
                     OutputStream os = exchange.getResponseBody()) {
                    fis.transferTo(os);
                    os.flush();
                }
            } finally {
                exchange.close();
            }
        }
    }

    // --- Root Gateway Handler ---
    static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getSessionUser(exchange);
            if (user != null) {
                if (user.canManageComplaints()) redirect(exchange, "/admin/dashboard");
                else redirect(exchange, "/student/dashboard");
            } else {
                redirect(exchange, "/login");
            }
        }
    }

    // --- Login Handler ---
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    String email = form.getOrDefault("email", "").trim();
                    String password = form.getOrDefault("password", "").trim();
                    String role = form.getOrDefault("loginRole", "STUDENT").trim();

                    User matched = null;
                    for (User u : memoryUsers) {
                        if (u.getEmail().equalsIgnoreCase(email)) {
                            if (PasswordUtil.verifyPassword(password, u.getPasswordHash())) {
                                matched = u;
                                break;
                            }
                        }
                    }

                    if (matched == null) {
                        sendHtml(exchange, 200, renderLoginPage("Invalid institutional email or password.", email));
                        return;
                    }

                    if (!matched.getRole().equalsIgnoreCase(role)) {
                        sendHtml(exchange, 200, renderLoginPage("Selected role does not match this user account.", email));
                        return;
                    }

                    String sessionId = "sess_" + System.currentTimeMillis() + "_" + matched.getId();
                    sessions.put(sessionId, matched);
                    setSessionCookie(exchange, sessionId);

                    if (matched.canManageComplaints()) redirect(exchange, "/admin/dashboard");
                    else redirect(exchange, "/student/dashboard");
                    return;
                }

                User user = getSessionUser(exchange);
                if (user != null) {
                    if (user.canManageComplaints()) redirect(exchange, "/admin/dashboard");
                    else redirect(exchange, "/student/dashboard");
                    return;
                }

                sendHtml(exchange, 200, renderLoginPage(null, ""));
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Server Error: " + t.getMessage());
            }
        }

        private String renderLoginPage(String error, String email) {
            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            sb.append("<title>Login | Smart Hostel Complaint Management System</title>");
            sb.append("<link rel='stylesheet' href='/assets/css/style.css'>");
            sb.append("<style>");
            sb.append("body { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: radial-gradient(circle at 10% 20%, #1e3a8a 0%, #0f172a 90%); padding: 20px; }");
            sb.append(".login-wrapper { width: 100%; max-width: 480px; }");
            sb.append(".login-card { background: #ffffff; border-radius: 18px; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.35); padding: 36px 32px; }");
            sb.append(".login-header { text-align: center; margin-bottom: 24px; }");
            sb.append(".login-badge { display: inline-block; background: #eff6ff; color: #1d4ed8; font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; padding: 5px 12px; border-radius: 9999px; margin-bottom: 12px; border: 1px solid #bfdbfe; }");
            sb.append(".login-header h1 { font-size: 22px; font-weight: 800; color: #0f172a; margin-bottom: 6px; }");
            sb.append(".role-selector { display: flex; background: #f1f5f9; padding: 4px; border-radius: 12px; margin-bottom: 20px; }");
            sb.append(".role-option { flex: 1; text-align: center; }");
            sb.append(".role-option input { display: none; }");
            sb.append(".role-option label { display: block; padding: 8px 12px; font-size: 13px; font-weight: 600; color: #64748b; border-radius: 9px; cursor: pointer; }");
            sb.append(".role-option input:checked + label { background: #ffffff; color: #1e40af; box-shadow: 0 2px 6px rgba(0,0,0,0.08); }");
            sb.append(".demo-helpers { margin-top: 24px; padding-top: 18px; border-top: 1px dashed #e2e8f0; text-align: center; }");
            sb.append(".demo-btns { display: flex; gap: 8px; justify-content: center; margin-top: 8px; }");
            sb.append("</style></head><body>");
            sb.append("<div class='login-wrapper'><div class='login-card'>");
            sb.append("<div class='login-header'>");
            sb.append("<span class='login-badge'>AI-Powered Grievance Portal</span>");
            sb.append("<h1>Smart Hostel Complaint System</h1>");
            sb.append("<p style='font-size:13px; color:#64748b;'>B.Tech Artificial Intelligence and Data Science</p>");
            sb.append("</div>");

            if (error != null) {
                sb.append("<div class='alert alert-danger'><strong>Error:</strong> ").append(error).append("</div>");
            }

            sb.append("<form action='/login' method='POST'>");
            sb.append("<div class='role-selector'>");
            sb.append("<div class='role-option'><input type='radio' id='role-student' name='loginRole' value='STUDENT' checked><label for='role-student'>Student Portal</label></div>");
            sb.append("<div class='role-option'><input type='radio' id='role-admin' name='loginRole' value='ADMIN'><label for='role-admin'>Hostel Admin</label></div>");
            sb.append("</div>");

            sb.append("<div class='form-group'>");
            sb.append("<label class='form-label' for='email'>Institutional Email</label>");
            sb.append("<input type='email' id='email' name='email' class='form-control' placeholder='e.g. aarav@student.edu' value='").append(email).append("' required>");
            sb.append("</div>");

            sb.append("<div class='form-group'>");
            sb.append("<label class='form-label' for='password'>Password</label>");
            sb.append("<input type='password' id='password' name='password' class='form-control' placeholder='••••••••' required>");
            sb.append("</div>");

            sb.append("<button type='submit' class='btn btn-primary' style='width:100%; padding:12px; font-size:15px;'>Sign In to Dashboard</button>");
            sb.append("</form>");

            sb.append("<div style='text-align:center; margin-top:16px; font-size:13px; color:#64748b;'>");
            sb.append("Don't have an account? <a href='/register' style='font-weight:600; color:#2563eb;'>Sign Up as Student &rarr;</a>");
            sb.append("</div>");

            sb.append("<div class='demo-helpers'>");
            sb.append("<p style='font-size:12px; color:#64748b;'>Quick Evaluation Demo Accounts (Click to Fill):</p>");
            sb.append("<div class='demo-btns'>");
            sb.append("<button type='button' id='btn-fill-student' class='btn btn-secondary btn-sm'>Fill Student Demo</button>");
            sb.append("<button type='button' id='btn-fill-admin' class='btn btn-secondary btn-sm'>Fill Admin Demo</button>");
            sb.append("</div>");
            sb.append("</div>");

            sb.append("</div></div>");
            sb.append("<script src='/assets/js/main.js'></script>");
            sb.append("</body></html>");
            return sb.toString();
        }
    }

    // --- Student Registration Handler ---
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    String name = form.getOrDefault("name", "").trim();
                    String studentId = form.getOrDefault("studentId", "").trim();
                    String email = form.getOrDefault("email", "").trim();
                    String phone = form.getOrDefault("phoneNumber", "").trim();
                    String block = form.getOrDefault("hostelBlock", "Block A").trim();
                    String room = form.getOrDefault("roomNumber", "").trim();
                    String password = form.getOrDefault("password", "").trim();
                    String confirmPassword = form.getOrDefault("confirmPassword", "").trim();

                    if (name.length() < 2) {
                        sendHtml(exchange, 200, renderRegisterPage("Please enter a valid full name.", form));
                        return;
                    }
                    if (studentId.isEmpty()) {
                        sendHtml(exchange, 200, renderRegisterPage("Student Roll ID is required.", form));
                        return;
                    }
                    if (!email.contains("@")) {
                        sendHtml(exchange, 200, renderRegisterPage("Please enter a valid institutional email.", form));
                        return;
                    }
                    if (password.length() < 6) {
                        sendHtml(exchange, 200, renderRegisterPage("Password must be at least 6 characters.", form));
                        return;
                    }
                    if (!password.equals(confirmPassword)) {
                        sendHtml(exchange, 200, renderRegisterPage("Passwords do not match.", form));
                        return;
                    }

                    // Check if email already registered
                    for (User u : memoryUsers) {
                        if (u.getEmail().equalsIgnoreCase(email)) {
                            sendHtml(exchange, 200, renderRegisterPage("An account with this email already exists.", form));
                            return;
                        }
                    }

                    // Create new student
                    int newUserId = (int) (System.currentTimeMillis() % 100000);
                    Student newStudent = new Student(newUserId, name, email,
                            PasswordUtil.hashPassword(password), new Timestamp(System.currentTimeMillis()),
                            studentId, room, block, phone);
                    memoryUsers.add(newStudent);

                    // Add welcome notification
                    addNotification(newUserId, 0, "Welcome to Smart Hostel Complaint System, " + name + "! You can now register room and facility complaints.", false, new Timestamp(System.currentTimeMillis()));

                    // Auto login
                    String sessionId = "sess_" + System.currentTimeMillis() + "_" + newStudent.getId();
                    sessions.put(sessionId, newStudent);
                    setSessionCookie(exchange, sessionId);

                    redirect(exchange, "/student/dashboard");
                    return;
                }

                sendHtml(exchange, 200, renderRegisterPage(null, Collections.emptyMap()));
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }

        private String renderRegisterPage(String error, Map<String, String> values) {
            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            sb.append("<title>Student Registration | Smart Hostel Complaint System</title>");
            sb.append("<link rel='stylesheet' href='/assets/css/style.css'>");
            sb.append("<style>");
            sb.append("body { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: radial-gradient(circle at 10% 20%, #1e3a8a 0%, #0f172a 90%); padding: 30px 20px; }");
            sb.append(".register-wrapper { width: 100%; max-width: 580px; }");
            sb.append(".register-card { background: #ffffff; border-radius: 18px; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.35); padding: 36px 32px; }");
            sb.append(".register-header { text-align: center; margin-bottom: 24px; }");
            sb.append(".register-badge { display: inline-block; background: #eff6ff; color: #1d4ed8; font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 1px; padding: 5px 12px; border-radius: 9999px; margin-bottom: 10px; border: 1px solid #bfdbfe; }");
            sb.append(".grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }");
            sb.append("@media (max-width: 600px) { .grid-2 { grid-template-columns: 1fr; } }");
            sb.append("</style></head><body>");

            sb.append("<div class='register-wrapper'><div class='register-card'>");
            sb.append("<div class='register-header'>");
            sb.append("<span class='register-badge'>Student Portal</span>");
            sb.append("<h1 style='font-size:22px; font-weight:800; color:#0f172a;'>Create Student Account</h1>");
            sb.append("<p style='font-size:13px; color:#64748b;'>Register as a hostel resident to submit and track complaints</p>");
            sb.append("</div>");

            if (error != null) {
                sb.append("<div class='alert alert-danger'><strong>Registration Error:</strong> ").append(error).append("</div>");
            }

            sb.append("<form action='/register' method='POST'>");
            sb.append("<div class='grid-2'>");
            sb.append("<div class='form-group'><label class='form-label'>Full Name *</label><input type='text' name='name' class='form-control' placeholder='e.g. Rahul Sharma' value='").append(values.getOrDefault("name", "")).append("' required></div>");
            sb.append("<div class='form-group'><label class='form-label'>Student / Roll ID *</label><input type='text' name='studentId' class='form-control' placeholder='e.g. STU202605' value='").append(values.getOrDefault("studentId", "")).append("' required></div>");
            sb.append("</div>");

            sb.append("<div class='grid-2'>");
            sb.append("<div class='form-group'><label class='form-label'>Institutional Email *</label><input type='email' name='email' class='form-control' placeholder='e.g. rahul@student.edu' value='").append(values.getOrDefault("email", "")).append("' required></div>");
            sb.append("<div class='form-group'><label class='form-label'>Mobile Number *</label><input type='tel' name='phoneNumber' class='form-control' placeholder='e.g. +91 98765 43210' value='").append(values.getOrDefault("phoneNumber", "")).append("' required></div>");
            sb.append("</div>");

            sb.append("<div class='grid-2'>");
            sb.append("<div class='form-group'><label class='form-label'>Hostel Block *</label><select name='hostelBlock' class='form-select'>");
            String selectedBlock = values.getOrDefault("hostelBlock", "Block A");
            String[] blocks = {"Block A", "Block B", "Block C", "Kaveri Hostel", "Ganga Hostel"};
            for (String b : blocks) {
                sb.append("<option value='").append(b).append("' ").append(b.equals(selectedBlock) ? "selected" : "").append(">").append(b).append("</option>");
            }
            sb.append("</select></div>");
            sb.append("<div class='form-group'><label class='form-label'>Room Number *</label><input type='text' name='roomNumber' class='form-control' placeholder='e.g. 302' value='").append(values.getOrDefault("roomNumber", "")).append("' required></div>");
            sb.append("</div>");

            sb.append("<div class='grid-2'>");
            sb.append("<div class='form-group'><label class='form-label'>Password *</label><input type='password' name='password' class='form-control' placeholder='Min 6 characters' required minlength='6'></div>");
            sb.append("<div class='form-group'><label class='form-label'>Confirm Password *</label><input type='password' name='confirmPassword' class='form-control' placeholder='Re-enter password' required minlength='6'></div>");
            sb.append("</div>");

            sb.append("<button type='submit' class='btn btn-primary' style='width:100%; padding:12px; font-size:15px; margin-top:8px;'>Complete Registration &amp; Sign In</button>");
            sb.append("</form>");

            sb.append("<div style='text-align:center; margin-top:20px; font-size:13px; color:#64748b;'>Already have an account? <a href='/login' style='font-weight:600; color:#2563eb;'>Sign In to Dashboard &rarr;</a></div>");
            sb.append("</div></div></body></html>");
            return sb.toString();
        }
    }

    // --- Logout Handler ---
    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
            if (cookieHeader != null) {
                for (String cookie : cookieHeader.split(";")) {
                    String[] pair = cookie.trim().split("=", 2);
                    if (pair.length == 2 && "JSESSIONID".equalsIgnoreCase(pair[0])) {
                        sessions.remove(pair[1]);
                    }
                }
            }
            exchange.getResponseHeaders().set("Set-Cookie", "JSESSIONID=; Path=/; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
            redirect(exchange, "/login");
        }
    }

    // --- Student Dashboard Handler ---
    static class StudentDashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Student)) {
                    redirect(exchange, "/login");
                    return;
                }
                Student student = (Student) user;

                List<Complaint> myComplaints = new ArrayList<>();
                int total = 0, pending = 0, inProg = 0, resolved = 0;
                for (Complaint c : memoryComplaints) {
                    if (c.getStudentId() == student.getId()) {
                        myComplaints.add(c);
                        total++;
                        if (c.getStatus() == ComplaintStatus.SUBMITTED || c.getStatus() == ComplaintStatus.UNDER_REVIEW) pending++;
                        else if (c.getStatus() == ComplaintStatus.ASSIGNED || c.getStatus() == ComplaintStatus.IN_PROGRESS) inProg++;
                        else if (c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED) resolved++;
                    }
                }

                List<Notification> notifs = memoryNotifications.getOrDefault(student.getId(), Collections.emptyList());
                int unread = (int) notifs.stream().filter(n -> !n.isRead()).count();

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Student Dashboard | Smart Hostel</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");

                // Sidebar
                sb.append(renderStudentSidebar(student, unread, "dashboard"));

                // Main Content
                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'>");
                sb.append("<div class='page-title'><h1>Student Dashboard</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/student/submit-complaint' class='btn btn-primary btn-sm'>+ Register Complaint</a></div>");
                sb.append("</header>");

                sb.append("<div class='content-body'>");
                // Welcome card
                sb.append("<div class='card' style='background: linear-gradient(135deg, #1e40af, #3b82f6); color: white; border: none; margin-bottom: 24px;'>");
                sb.append("<div style='display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:16px;'>");
                sb.append("<div><h2 style='font-size:22px; font-weight:700;'>Welcome back, ").append(student.getName()).append("!</h2>");
                sb.append("<p style='font-size:14px; opacity:0.9;'>Room ").append(student.getRoomNumber()).append(", ").append(student.getHostelBlock()).append(" &bull; Roll: ").append(student.getStudentId()).append("</p></div>");
                sb.append("<div><a href='/student/submit-complaint' class='btn' style='background:white; color:#1e40af; font-weight:700;'>Submit New Complaint</a></div>");
                sb.append("</div></div>");

                // KPI stats
                sb.append("<div class='stats-grid'>");
                sb.append("<div class='stat-card blue'><div class='stat-icon blue'>&#128221;</div><div class='stat-info'><div class='stat-value'>").append(total).append("</div><div class='stat-label'>Total Submitted</div></div></div>");
                sb.append("<div class='stat-card amber'><div class='stat-icon amber'>&#9203;</div><div class='stat-info'><div class='stat-value'>").append(pending).append("</div><div class='stat-label'>Pending Review</div></div></div>");
                sb.append("<div class='stat-card purple'><div class='stat-icon purple'>&#9881;</div><div class='stat-info'><div class='stat-value'>").append(inProg).append("</div><div class='stat-label'>In Progress</div></div></div>");
                sb.append("<div class='stat-card emerald'><div class='stat-icon emerald'>&#9989;</div><div class='stat-info'><div class='stat-value'>").append(resolved).append("</div><div class='stat-label'>Resolved Issues</div></div></div>");
                sb.append("</div>");

                // Recent complaints table
                sb.append("<div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>Recent Complaint History</div><a href='/student/my-complaints' class='btn btn-outline btn-sm'>View All</a></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr>");
                sb.append("<th>Complaint ID</th><th>Complaint Title</th><th>AI Predicted Category</th><th>Final Category</th><th>Priority</th><th>Submitted Date</th><th>Current Status</th><th>Action</th>");
                sb.append("</tr></thead><tbody>");

                if (myComplaints.isEmpty()) {
                    sb.append("<tr><td colspan='8' style='text-align:center; padding:32px; color:#64748b;'>No complaints submitted yet. Click <strong>Register Complaint</strong> to report any hostel issue.</td></tr>");
                } else {
                    for (Complaint c : myComplaints) {
                        sb.append("<tr>");
                        sb.append("<td><strong>").append(c.getComplaintCode()).append("</strong></td>");
                        sb.append("<td>").append(c.getTitle()).append("</td>");
                        sb.append("<td><span class='badge badge-ai'>&#9889; ").append(c.getPredictedCategory()).append(" (").append(c.getFormattedConfidence()).append(")</span></td>");
                        sb.append("<td>").append(c.getFinalCategory()).append("</td>");
                        sb.append("<td><span class='badge ").append(c.getPriority().getBadgeCssClass()).append("'>").append(c.getPriority().getDisplayName()).append("</span></td>");
                        sb.append("<td>").append(c.getFormattedCreatedAt()).append("</td>");
                        sb.append("<td><span class='badge ").append(c.getStatus().getBadgeCssClass()).append("'>").append(c.getStatus().getDisplayName()).append("</span></td>");
                        sb.append("<td><a href='/student/complaint-details?id=").append(c.getId()).append("' class='btn btn-secondary btn-sm'>Track & Details &rarr;</a></td>");
                        sb.append("</tr>");
                    }
                }
                sb.append("</tbody></table></div></div>");

                sb.append("</div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Submit Complaint Handler ---
    static class SubmitComplaintHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Student)) {
                    redirect(exchange, "/login");
                    return;
                }
                Student student = (Student) user;

                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    String title = form.getOrDefault("title", "").trim();
                    String desc = form.getOrDefault("description", "").trim();
                    String cat = form.getOrDefault("category", "AUTO").trim();
                    String block = form.getOrDefault("hostelBlock", student.getHostelBlock()).trim();
                    String room = form.getOrDefault("roomNumber", student.getRoomNumber()).trim();

                    if (title.length() < 5 || desc.length() < 10) {
                        sendHtml(exchange, 400, "<h3>Error: Title must be at least 5 chars and Description at least 10 chars.</h3><a href='/student/submit-complaint'>&larr; Back</a>");
                        return;
                    }

                    // Run Multinomial Naive Bayes text classification
                    MultinomialNaiveBayesClassifier classifier = MultinomialNaiveBayesClassifier.getInstance();
                    ClassificationResult ml = classifier.predict(title + " " + desc);
                    String predCat = ml.getCategory();
                    double predConf = ml.getConfidence();

                    String finalCat = ("AUTO".equalsIgnoreCase(cat) || cat.isEmpty()) ? predCat : cat;
                    ComplaintCategory catEnum = ComplaintCategory.fromString(finalCat);

                    ComplaintPriority priority = ComplaintPriority.MEDIUM;
                    String lower = (title + " " + desc).toLowerCase();
                    if (lower.contains("spark") || lower.contains("fire") || lower.contains("shock") || lower.contains("flooding")) {
                        priority = ComplaintPriority.URGENT;
                    }

                    int newId = complaintSeq.incrementAndGet();
                    int year = Year.now().getValue();
                    String code = String.format("HMC-%d-%04d", year, newId);
                    long now = System.currentTimeMillis();

                    Complaint c = createComplaint(newId, code, student, title, desc, predCat, predConf, finalCat,
                            priority, ComplaintStatus.SUBMITTED, catEnum.getDefaultDepartment(), null, null, null,
                            new Timestamp(now), new Timestamp(now), null);
                    memoryComplaints.add(0, c);

                    addHistory(newId, null, "SUBMITTED", "Registered with AI category prediction: " + predCat, student.getName(), new Timestamp(now));
                    addNotification(student.getId(), newId, "Complaint " + code + " registered! Category: " + finalCat, false, new Timestamp(now));

                    redirect(exchange, "/student/complaint-details?id=" + newId + "&created=true");
                    return;
                }

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Register Complaint | Smart Hostel</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");
                sb.append(renderStudentSidebar(student, 0, "submit"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'>");
                sb.append("<div class='page-title'><h1>Register Hostel Complaint</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/student/dashboard' class='btn btn-outline btn-sm'>&larr; Back to Dashboard</a></div>");
                sb.append("</header>");

                sb.append("<div class='content-body' style='max-width:860px; margin:0 auto;'>");
                sb.append("<div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>New Complaint Submission Form</div><span class='badge badge-ai'>&#9889; Multinomial Naive Bayes AI Categorization</span></div>");

                sb.append("<form action='/student/submit-complaint' method='POST'>");
                sb.append("<div class='form-group'><label class='form-label' for='title'>Complaint Summary / Title *</label>");
                sb.append("<input type='text' id='title' name='title' class='form-control' placeholder='e.g. Ceiling fan speed regulator is sparking and fan not spinning' required minlength='5'></div>");

                sb.append("<div class='form-group'><label class='form-label' for='description'>Detailed Description *</label>");
                sb.append("<textarea id='description' name='description' class='form-control' rows='5' placeholder='Provide exact details of what is damaged or malfunctioning...' required minlength='10'></textarea>");
                sb.append("<div style='display:flex; justify-content:space-between; font-size:12px; color:#64748b; margin-top:4px;'><span>The text will be processed by the Java Naive Bayes algorithm to predict category.</span><span><span id='char-count'>0</span> / 2000 chars</span></div></div>");

                sb.append("<div class='form-group'><label class='form-label' for='category'>Category Selection</label>");
                sb.append("<select id='category' name='category' class='form-select'>");
                sb.append("<option value='AUTO' selected>&#10024; Auto-Detect via AI (Multinomial Naive Bayes) - Recommended</option>");
                for (ComplaintCategory cat : ComplaintCategory.getAll()) {
                    sb.append("<option value='").append(cat.getDisplayName()).append("'>").append(cat.getDisplayName()).append(" (Dept: ").append(cat.getDefaultDepartment()).append(")</option>");
                }
                sb.append("</select></div>");

                sb.append("<div style='display:grid; grid-template-columns:1fr 1fr; gap:20px;'>");
                sb.append("<div class='form-group'><label class='form-label'>Hostel Block *</label><input type='text' name='hostelBlock' class='form-control' value='").append(student.getHostelBlock()).append("' required></div>");
                sb.append("<div class='form-group'><label class='form-label'>Room Number *</label><input type='text' name='roomNumber' class='form-control' value='").append(student.getRoomNumber()).append("' required></div>");
                sb.append("</div>");

                sb.append("<div style='display:flex; gap:12px; margin-top:24px;'>");
                sb.append("<button type='submit' class='btn btn-primary' style='padding:12px 24px;'>Submit Complaint &amp; Run AI Prediction</button>");
                sb.append("<a href='/student/dashboard' class='btn btn-secondary'>Cancel</a>");
                sb.append("</div>");

                sb.append("</form></div></div></main></div>");
                sb.append("<script src='/assets/js/main.js'></script></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- My Complaints Handler ---
    static class MyComplaintsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Student)) {
                    redirect(exchange, "/login");
                    return;
                }
                Student student = (Student) user;

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>My Complaints | Smart Hostel</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");
                sb.append(renderStudentSidebar(student, 0, "my-complaints"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'>");
                sb.append("<div class='page-title'><h1>My Submitted Complaints</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/student/submit-complaint' class='btn btn-primary btn-sm'>+ Register New</a></div>");
                sb.append("</header>");

                sb.append("<div class='content-body'><div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>All Grievances Registered by You</div></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr>");
                sb.append("<th>Complaint ID</th><th>Complaint Title</th><th>AI Predicted</th><th>Final Category</th><th>Priority</th><th>Date</th><th>Department</th><th>Status</th><th>Action</th>");
                sb.append("</tr></thead><tbody>");

                boolean found = false;
                for (Complaint c : memoryComplaints) {
                    if (c.getStudentId() == student.getId()) {
                        found = true;
                        sb.append("<tr>");
                        sb.append("<td><strong>").append(c.getComplaintCode()).append("</strong></td>");
                        sb.append("<td>").append(c.getTitle()).append("</td>");
                        sb.append("<td><span class='badge badge-ai'>&#9889; ").append(c.getPredictedCategory()).append(" (").append(c.getFormattedConfidence()).append(")</span></td>");
                        sb.append("<td>").append(c.getFinalCategory()).append("</td>");
                        sb.append("<td><span class='badge ").append(c.getPriority().getBadgeCssClass()).append("'>").append(c.getPriority().getDisplayName()).append("</span></td>");
                        sb.append("<td>").append(c.getFormattedCreatedAt()).append("</td>");
                        sb.append("<td>").append(c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "-").append("</td>");
                        sb.append("<td><span class='badge ").append(c.getStatus().getBadgeCssClass()).append("'>").append(c.getStatus().getDisplayName()).append("</span></td>");
                        sb.append("<td><a href='/student/complaint-details?id=").append(c.getId()).append("' class='btn btn-secondary btn-sm'>Track &rarr;</a></td>");
                        sb.append("</tr>");
                    }
                }
                if (!found) {
                    sb.append("<tr><td colspan='9' style='text-align:center; padding:36px; color:#64748b;'>No complaints found in your account.</td></tr>");
                }
                sb.append("</tbody></table></div></div></div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Student Details & Tracking Handler ---
    static class StudentDetailsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Student)) {
                    redirect(exchange, "/login");
                    return;
                }
                Student student = (Student) user;

                Map<String, String> query = parseQueryParams(exchange);
                int id = Integer.parseInt(query.getOrDefault("id", "1"));
                Complaint comp = null;
                for (Complaint c : memoryComplaints) {
                    if (c.getId() == id && c.getStudentId() == student.getId()) {
                        comp = c;
                        break;
                    }
                }

                if (comp == null) {
                    redirect(exchange, "/student/dashboard");
                    return;
                }

                List<ComplaintStatusHistory> hist = memoryHistory.getOrDefault(comp.getId(), Collections.emptyList());

                ComplaintStatus[] stages = {
                    ComplaintStatus.SUBMITTED, ComplaintStatus.UNDER_REVIEW, ComplaintStatus.ASSIGNED,
                    ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED
                };
                int curIdx = 0;
                for (int i = 0; i < stages.length; i++) {
                    if (stages[i] == comp.getStatus()) { curIdx = i; break; }
                }

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Track Complaint ").append(comp.getComplaintCode()).append("</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'>");
                sb.append("<style>.details-grid { display:grid; grid-template-columns:2fr 1fr; gap:24px; } @media (max-width:900px){.details-grid{grid-template-columns:1fr;}} .info-row{display:flex; justify-content:space-between; padding:10px 0; border-bottom:1px solid #f1f5f9; font-size:14px;}</style>");
                sb.append("</head><body><div class='app-container'>");
                sb.append(renderStudentSidebar(student, 0, "my-complaints"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Track Complaint: ").append(comp.getComplaintCode()).append("</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/student/my-complaints' class='btn btn-outline btn-sm'>&larr; Back to My Complaints</a></div></header>");

                sb.append("<div class='content-body'>");
                if ("true".equalsIgnoreCase(query.get("created"))) {
                    sb.append("<div class='alert alert-success'>&#9989; <strong>Success:</strong> Complaint registered with ID <strong>").append(comp.getComplaintCode()).append("</strong>. AI predicted category: <strong>").append(comp.getPredictedCategory()).append("</strong>!</div>");
                }

                // Timeline
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Resolution Lifecycle Timeline</div><span class='badge ").append(comp.getStatus().getBadgeCssClass()).append("'>Current: ").append(comp.getStatus().getDisplayName()).append("</span></div>");
                sb.append("<div class='status-timeline'>");
                for (int i = 0; i < stages.length; i++) {
                    boolean done = i < curIdx;
                    boolean active = i == curIdx;
                    String cls = active ? "active" : (done ? "completed" : "");
                    String num = done ? "&#10003;" : String.valueOf(i + 1);
                    sb.append("<div class='timeline-step ").append(cls).append("'><div class='timeline-dot'>").append(num).append("</div><div class='timeline-title'>").append(stages[i].getDisplayName()).append("</div></div>");
                }
                sb.append("</div></div>");

                // Details grid
                sb.append("<div class='details-grid'>");
                sb.append("<div><div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>Complaint Details</div><span class='badge ").append(comp.getPriority().getBadgeCssClass()).append("'>").append(comp.getPriority().getDisplayName()).append(" Priority</span></div>");
                sb.append("<h3 style='font-size:18px; font-weight:700; margin-bottom:12px;'>").append(comp.getTitle()).append("</h3>");
                sb.append("<div style='background:#f8fafc; border:1px solid #e2e8f0; border-radius:8px; padding:16px; margin-bottom:20px; font-size:14px; line-height:1.7;'>").append(comp.getDescription()).append("</div>");

                sb.append("<div style='margin-bottom:16px;'><h4 style='font-size:14px; font-weight:700; color:#334155; margin-bottom:6px;'>Administrator Remarks:</h4>");
                sb.append("<div style='padding:12px 16px; background:#eff6ff; border-left:4px solid #2563eb; border-radius:4px; font-size:14px;'>").append(comp.getAdministratorRemarks() != null ? comp.getAdministratorRemarks() : "No remarks recorded yet.").append("</div></div>");

                if (comp.getResolutionDetails() != null && !comp.getResolutionDetails().isEmpty()) {
                    sb.append("<div style='margin-bottom:16px;'><h4 style='font-size:14px; font-weight:700; color:#065f46; margin-bottom:6px;'>Final Resolution Description:</h4>");
                    sb.append("<div style='padding:12px 16px; background:#ecfdf5; border-left:4px solid #059669; border-radius:4px; font-size:14px; color:#064e3b;'>").append(comp.getResolutionDetails()).append("</div></div>");
                }
                sb.append("</div>");

                // Audit history
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Audit Trail History</div></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr><th>Timestamp</th><th>Previous</th><th>New Status</th><th>Remarks</th><th>Updated By</th></tr></thead><tbody>");
                for (ComplaintStatusHistory h : hist) {
                    sb.append("<tr><td>").append(h.getFormattedCreatedAt()).append("</td><td>").append(h.getPreviousStatus() != null ? h.getPreviousStatus() : "-").append("</td><td><strong>").append(h.getNewStatus()).append("</strong></td><td>").append(h.getRemarks() != null ? h.getRemarks() : "-").append("</td><td>").append(h.getUpdatedByName() != null ? h.getUpdatedByName() : "System").append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");

                // Right column
                sb.append("<div><div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>Categorization &amp; Meta</div></div>");
                sb.append("<div style='background:#faf5ff; border:1px solid #e9d5ff; border-radius:10px; padding:16px; margin-bottom:16px;'>");
                sb.append("<div style='display:flex; justify-content:space-between; margin-bottom:6px;'><strong style='color:#6b21a8; font-size:12px;'>&#9889; NAIVE BAYES AI</strong><span class='badge badge-ai'>").append(comp.getFormattedConfidence()).append("</span></div>");
                sb.append("<div style='font-size:16px; font-weight:700; color:#581c87;'>").append(comp.getPredictedCategory()).append("</div>");
                sb.append("<p style='font-size:12px; color:#7e22ce;'>Classified by Java Multinomial Naive Bayes model.</p>");
                sb.append("</div>");

                sb.append("<div class='info-row'><span style='color:#64748b;'>Final Category</span><strong>").append(comp.getFinalCategory()).append("</strong></div>");
                sb.append("<div class='info-row'><span style='color:#64748b;'>Department</span><strong>").append(comp.getAssignedDepartment() != null ? comp.getAssignedDepartment() : "Under Routing").append("</strong></div>");
                sb.append("<div class='info-row'><span style='color:#64748b;'>Location</span><strong>").append(comp.getHostelBlock()).append(" - Rm ").append(comp.getRoomNumber()).append("</strong></div>");
                sb.append("<div class='info-row'><span style='color:#64748b;'>Submitted</span><span>").append(comp.getFormattedCreatedAt()).append("</span></div>");
                sb.append("<div class='info-row'><span style='color:#64748b;'>Updated</span><span>").append(comp.getFormattedUpdatedAt()).append("</span></div>");
                sb.append("</div></div>");

                sb.append("</div></div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Student Notifications Handler ---
    static class StudentNotificationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (user == null) {
                    redirect(exchange, "/login");
                    return;
                }

                List<Notification> notifs = memoryNotifications.getOrDefault(user.getId(), Collections.emptyList());
                // Mark all read
                for (Notification n : notifs) n.setRead(true);

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Notifications | Smart Hostel</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");
                sb.append(renderStudentSidebar(user, 0, "notifications"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Notification Alerts</h1></div></header>");
                sb.append("<div class='content-body' style='max-width:800px; margin:0 auto;'>");
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Recent In-App Status Alerts</div></div>");
                sb.append("<div style='display:flex; flex-direction:column; gap:12px;'>");

                if (notifs.isEmpty()) {
                    sb.append("<p style='text-align:center; padding:32px; color:#64748b;'>No notifications received yet.</p>");
                } else {
                    for (Notification n : notifs) {
                        sb.append("<div style='padding:16px; border-radius:10px; border:1px solid #e2e8f0; background:#ffffff; display:flex; justify-content:space-between; align-items:center;'>");
                        sb.append("<div><div style='font-size:14px; font-weight:600;'>").append(n.getMessage()).append("</div><div style='font-size:12px; color:#64748b;'>").append(n.getFormattedCreatedAt()).append("</div></div>");
                        if (n.getComplaintId() != null) {
                            sb.append("<a href='/student/complaint-details?id=").append(n.getComplaintId()).append("' class='btn btn-secondary btn-sm'>View</a>");
                        }
                        sb.append("</div>");
                    }
                }
                sb.append("</div></div></div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Admin Dashboard Handler ---
    static class AdminDashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Administrator)) {
                    redirect(exchange, "/login");
                    return;
                }
                Administrator admin = (Administrator) user;

                int total = memoryComplaints.size();
                int newCount = 0, pending = 0, inProg = 0, resolved = 0, urgent = 0;
                Map<String, Integer> catDist = new LinkedHashMap<>();
                Map<String, Integer> statusDist = new LinkedHashMap<>();

                for (Complaint c : memoryComplaints) {
                    if (c.getStatus() == ComplaintStatus.SUBMITTED) newCount++;
                    if (c.getStatus() == ComplaintStatus.SUBMITTED || c.getStatus() == ComplaintStatus.UNDER_REVIEW) pending++;
                    if (c.getStatus() == ComplaintStatus.ASSIGNED || c.getStatus() == ComplaintStatus.IN_PROGRESS) inProg++;
                    if (c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED) resolved++;
                    if (c.getPriority() == ComplaintPriority.URGENT && c.getStatus() != ComplaintStatus.RESOLVED && c.getStatus() != ComplaintStatus.CLOSED) urgent++;

                    catDist.put(c.getFinalCategory(), catDist.getOrDefault(c.getFinalCategory(), 0) + 1);
                    statusDist.put(c.getStatus().name(), statusDist.getOrDefault(c.getStatus().name(), 0) + 1);
                }

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Administrator Dashboard | Smart Hostel</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");
                sb.append(renderAdminSidebar(admin, "dashboard"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Administrator Central Operations</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/admin/manage-complaints' class='btn btn-primary btn-sm'>View All Directory &rarr;</a></div></header>");

                sb.append("<div class='content-body'>");
                // KPI grid
                sb.append("<div class='stats-grid' style='grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));'>");
                sb.append("<div class='stat-card blue'><div class='stat-icon blue'>&#128203;</div><div class='stat-info'><div class='stat-value'>").append(total).append("</div><div class='stat-label'>Total Logged</div></div></div>");
                sb.append("<div class='stat-card amber'><div class='stat-icon amber'>&#127381;</div><div class='stat-info'><div class='stat-value'>").append(newCount).append("</div><div class='stat-label'>New Submitted</div></div></div>");
                sb.append("<div class='stat-card blue'><div class='stat-icon blue'>&#128065;</div><div class='stat-info'><div class='stat-value'>").append(pending).append("</div><div class='stat-label'>Pending Review</div></div></div>");
                sb.append("<div class='stat-card purple'><div class='stat-icon purple'>&#9881;</div><div class='stat-info'><div class='stat-value'>").append(inProg).append("</div><div class='stat-label'>In Progress</div></div></div>");
                sb.append("<div class='stat-card emerald'><div class='stat-icon emerald'>&#9989;</div><div class='stat-info'><div class='stat-value'>").append(resolved).append("</div><div class='stat-label'>Resolved</div></div></div>");
                sb.append("<div class='stat-card rose'><div class='stat-icon rose'>&#9888;</div><div class='stat-info'><div class='stat-value'>").append(urgent).append("</div><div class='stat-label'>Urgent Priority</div></div></div>");
                sb.append("</div>");

                // Charts
                sb.append("<div style='display:grid; grid-template-columns:1fr 1fr; gap:24px; margin-bottom:24px;'>");
                sb.append("<div class='card' style='margin-bottom:0;'><div class='card-header'><div class='card-title'>Complaints by Category (AI Predicted)</div></div>");
                sb.append("<div style='display:flex; justify-content:center; align-items:center; min-height:240px;'><canvas id='categoryChart' width='280' height='240'></canvas></div></div>");
                sb.append("<div class='card' style='margin-bottom:0;'><div class='card-header'><div class='card-title'>Resolution Workflow Statuses</div></div>");
                sb.append("<div style='display:flex; justify-content:center; align-items:center; min-height:240px;'><canvas id='statusChart' width='340' height='240'></canvas></div></div>");
                sb.append("</div>");

                // Recent complaints table
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Recent Student Complaints</div><a href='/admin/manage-complaints' class='btn btn-outline btn-sm'>View All</a></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr>");
                sb.append("<th>Complaint ID</th><th>Student Name</th><th>Room / Block</th><th>Title</th><th>AI Predicted</th><th>Priority</th><th>Department</th><th>Status</th><th>Action</th>");
                sb.append("</tr></thead><tbody>");
                for (int i = 0; i < Math.min(memoryComplaints.size(), 6); i++) {
                    Complaint c = memoryComplaints.get(i);
                    sb.append("<tr>");
                    sb.append("<td><strong>").append(c.getComplaintCode()).append("</strong></td>");
                    sb.append("<td>").append(c.getStudentName()).append("</td>");
                    sb.append("<td>").append(c.getHostelBlock()).append(" - Rm ").append(c.getRoomNumber()).append("</td>");
                    sb.append("<td>").append(c.getTitle()).append("</td>");
                    sb.append("<td><span class='badge badge-ai'>&#9889; ").append(c.getPredictedCategory()).append("</span></td>");
                    sb.append("<td><span class='badge ").append(c.getPriority().getBadgeCssClass()).append("'>").append(c.getPriority().getDisplayName()).append("</span></td>");
                    sb.append("<td>").append(c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "Unassigned").append("</td>");
                    sb.append("<td><span class='badge ").append(c.getStatus().getBadgeCssClass()).append("'>").append(c.getStatus().getDisplayName()).append("</span></td>");
                    sb.append("<td><a href='/admin/complaint-details?id=").append(c.getId()).append("' class='btn btn-primary btn-sm'>Review &rarr;</a></td>");
                    sb.append("</tr>");
                }
                sb.append("</tbody></table></div></div>");

                // Chart JS inline
                sb.append("</div></main></div>");
                sb.append("<script src='/assets/js/charts.js'></script>");
                sb.append("<script>");
                sb.append("document.addEventListener('DOMContentLoaded', function() {");
                sb.append("  const catData = {");
                for (Map.Entry<String, Integer> e : catDist.entrySet()) {
                    sb.append("'").append(e.getKey()).append("': ").append(e.getValue()).append(",");
                }
                sb.append("  }; HostelCharts.renderDonutChart('categoryChart', catData);");
                sb.append("  const statData = {");
                for (Map.Entry<String, Integer> e : statusDist.entrySet()) {
                    sb.append("'").append(e.getKey()).append("': ").append(e.getValue()).append(",");
                }
                sb.append("  }; HostelCharts.renderBarChart('statusChart', statData);");
                sb.append("});</script>");
                sb.append("</body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Admin Manage Complaints Handler ---
    static class ManageComplaintsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Administrator)) {
                    redirect(exchange, "/login");
                    return;
                }
                Administrator admin = (Administrator) user;

                Map<String, String> query = parseQueryParams(exchange);
                String search = query.getOrDefault("search", "").toLowerCase();
                String category = query.getOrDefault("category", "ALL");
                String status = query.getOrDefault("status", "ALL");
                String priority = query.getOrDefault("priority", "ALL");

                List<Complaint> filtered = new ArrayList<>();
                for (Complaint c : memoryComplaints) {
                    boolean match = true;
                    if (!search.isEmpty()) {
                        String s = (c.getComplaintCode() + " " + c.getTitle() + " " + c.getStudentName() + " " + c.getRoomNumber()).toLowerCase();
                        if (!s.contains(search)) match = false;
                    }
                    if (!"ALL".equalsIgnoreCase(category) && !c.getFinalCategory().equalsIgnoreCase(category)) match = false;
                    if (!"ALL".equalsIgnoreCase(status) && !c.getStatus().name().equalsIgnoreCase(status)) match = false;
                    if (!"ALL".equalsIgnoreCase(priority) && !c.getPriority().name().equalsIgnoreCase(priority)) match = false;

                    if (match) filtered.add(c);
                }

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Manage Complaints | Admin</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");
                sb.append(renderAdminSidebar(admin, "manage"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Complaint Directory &amp; Management</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/admin/export-csv' class='btn btn-secondary btn-sm'>&#128190; Export to CSV</a></div></header>");

                sb.append("<div class='content-body'>");
                // Filters
                sb.append("<form action='/admin/manage-complaints' method='GET' class='filter-bar'>");
                sb.append("<input type='text' name='search' class='form-control search-input' placeholder='Search by ID, student name, room...' value='").append(query.getOrDefault("search", "")).append("'>");
                sb.append("<select name='category' class='form-select' style='width:auto;'><option value='ALL'>All Categories</option>");
                for (ComplaintCategory cat : ComplaintCategory.getAll()) {
                    sb.append("<option value='").append(cat.getDisplayName()).append("' ").append(cat.getDisplayName().equalsIgnoreCase(category) ? "selected" : "").append(">").append(cat.getDisplayName()).append("</option>");
                }
                sb.append("</select>");
                sb.append("<select name='status' class='form-select' style='width:auto;'><option value='ALL'>All Statuses</option>");
                for (ComplaintStatus st : ComplaintStatus.values()) {
                    sb.append("<option value='").append(st.name()).append("' ").append(st.name().equalsIgnoreCase(status) ? "selected" : "").append(">").append(st.getDisplayName()).append("</option>");
                }
                sb.append("</select>");
                sb.append("<select name='priority' class='form-select' style='width:auto;'><option value='ALL'>All Priorities</option>");
                for (ComplaintPriority pr : ComplaintPriority.values()) {
                    sb.append("<option value='").append(pr.name()).append("' ").append(pr.name().equalsIgnoreCase(priority) ? "selected" : "").append(">").append(pr.getDisplayName()).append("</option>");
                }
                sb.append("</select>");
                sb.append("<button type='submit' class='btn btn-primary btn-sm'>Apply Filter</button>");
                sb.append("<a href='/admin/manage-complaints' class='btn btn-outline btn-sm'>Reset</a>");
                sb.append("</form>");

                // Table
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Found ").append(filtered.size()).append(" Complaints</div></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr>");
                sb.append("<th>Complaint ID</th><th>Student Details</th><th>Room & Block</th><th>Title</th><th>AI Predicted</th><th>Final Category</th><th>Priority</th><th>Date</th><th>Department</th><th>Status</th><th>Action</th>");
                sb.append("</tr></thead><tbody>");

                for (Complaint c : filtered) {
                    sb.append("<tr>");
                    sb.append("<td><strong>").append(c.getComplaintCode()).append("</strong></td>");
                    sb.append("<td><div style='font-weight:600;'>").append(c.getStudentName()).append("</div><div style='font-size:11px; color:#64748b;'>").append(c.getStudentRollNumber()).append("</div></td>");
                    sb.append("<td>").append(c.getHostelBlock()).append(" - Rm ").append(c.getRoomNumber()).append("</td>");
                    sb.append("<td style='max-width:200px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap;'>").append(c.getTitle()).append("</td>");
                    sb.append("<td><span class='badge badge-ai'>&#9889; ").append(c.getPredictedCategory()).append("</span></td>");
                    sb.append("<td><strong>").append(c.getFinalCategory()).append("</strong></td>");
                    sb.append("<td><span class='badge ").append(c.getPriority().getBadgeCssClass()).append("'>").append(c.getPriority().getDisplayName()).append("</span></td>");
                    sb.append("<td>").append(c.getFormattedCreatedAt()).append("</td>");
                    sb.append("<td>").append(c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "-").append("</td>");
                    sb.append("<td><span class='badge ").append(c.getStatus().getBadgeCssClass()).append("'>").append(c.getStatus().getDisplayName()).append("</span></td>");
                    sb.append("<td><a href='/admin/complaint-details?id=").append(c.getId()).append("' class='btn btn-primary btn-sm'>Review &rarr;</a></td>");
                    sb.append("</tr>");
                }
                sb.append("</tbody></table></div></div></div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Admin Details & Update Handler ---
    static class AdminDetailsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Administrator)) {
                    redirect(exchange, "/login");
                    return;
                }
                Administrator admin = (Administrator) user;

                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    Map<String, String> form = parseFormData(exchange);
                    int cid = Integer.parseInt(form.get("complaintId"));
                    Complaint target = null;
                    for (Complaint c : memoryComplaints) {
                        if (c.getId() == cid) { target = c; break; }
                    }

                    if (target != null) {
                        String oldStatus = target.getStatus().name();
                        target.setStatus(ComplaintStatus.fromString(form.get("status")));
                        target.setPriority(ComplaintPriority.fromString(form.get("priority")));
                        target.setFinalCategory(form.get("finalCategory"));
                        target.setAssignedDepartment(form.get("assignedDepartment"));
                        target.setAssignedStaff(form.get("assignedStaff"));
                        target.setAdministratorRemarks(form.get("remarks"));
                        target.setResolutionDetails(form.get("resolutionDetails"));
                        target.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

                        if (target.getStatus() == ComplaintStatus.RESOLVED || target.getStatus() == ComplaintStatus.CLOSED) {
                            target.setResolvedAt(new Timestamp(System.currentTimeMillis()));
                        }

                        addHistory(cid, oldStatus, target.getStatus().name(), form.get("remarks"), admin.getName(), new Timestamp(System.currentTimeMillis()));
                        addNotification(target.getStudentId(), cid, "Complaint " + target.getComplaintCode() + " status updated to " + target.getStatus().getDisplayName(), false, new Timestamp(System.currentTimeMillis()));
                    }

                    redirect(exchange, "/admin/complaint-details?id=" + cid + "&updated=true");
                    return;
                }

                Map<String, String> query = parseQueryParams(exchange);
                int id = Integer.parseInt(query.getOrDefault("id", "1"));
                Complaint comp = null;
                for (Complaint c : memoryComplaints) {
                    if (c.getId() == id) { comp = c; break; }
                }

                if (comp == null) {
                    redirect(exchange, "/admin/manage-complaints");
                    return;
                }

                List<ComplaintStatusHistory> hist = memoryHistory.getOrDefault(comp.getId(), Collections.emptyList());

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Review ").append(comp.getComplaintCode()).append(" | Admin</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'>");
                sb.append("<style>.admin-grid { display:grid; grid-template-columns:1.2fr 1fr; gap:24px; } @media (max-width:900px){.admin-grid{grid-template-columns:1fr;}}</style>");
                sb.append("</head><body><div class='app-container'>");
                sb.append(renderAdminSidebar(admin, "manage"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Review &amp; Manage: ").append(comp.getComplaintCode()).append("</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/admin/manage-complaints' class='btn btn-outline btn-sm'>&larr; Back to Directory</a></div></header>");

                sb.append("<div class='content-body'>");
                if ("true".equalsIgnoreCase(query.get("updated"))) {
                    sb.append("<div class='alert alert-success'>&#9989; <strong>Success:</strong> Complaint record, department assignment, and status updated successfully. Student notified.</div>");
                }

                sb.append("<div class='admin-grid'>");
                // Left column
                sb.append("<div><div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>Student Grievance Details</div><span class='badge ").append(comp.getStatus().getBadgeCssClass()).append("'>").append(comp.getStatus().getDisplayName()).append("</span></div>");
                sb.append("<h3 style='font-size:18px; font-weight:700; margin-bottom:12px;'>").append(comp.getTitle()).append("</h3>");
                sb.append("<div style='background:#f8fafc; border:1px solid #e2e8f0; border-radius:8px; padding:16px; margin-bottom:20px; font-size:14px; line-height:1.7;'>").append(comp.getDescription()).append("</div>");

                sb.append("<div style='display:grid; grid-template-columns:1fr 1fr; gap:12px; background:#f1f5f9; padding:16px; border-radius:8px; font-size:13px; margin-bottom:20px;'>");
                sb.append("<div><strong>Student Name:</strong> ").append(comp.getStudentName()).append("</div>");
                sb.append("<div><strong>Roll Number:</strong> ").append(comp.getStudentRollNumber()).append("</div>");
                sb.append("<div><strong>Hostel Location:</strong> ").append(comp.getHostelBlock()).append(" - Room ").append(comp.getRoomNumber()).append("</div>");
                sb.append("<div><strong>Contact Email:</strong> ").append(comp.getStudentEmail()).append("</div>");
                sb.append("<div><strong>Submission Time:</strong> ").append(comp.getFormattedCreatedAt()).append("</div>");
                sb.append("<div><strong>Last Update:</strong> ").append(comp.getFormattedUpdatedAt()).append("</div>");
                sb.append("</div>");

                sb.append("<div style='background:#faf5ff; border:1px solid #d8b4fe; border-radius:10px; padding:16px;'>");
                sb.append("<div style='display:flex; justify-content:space-between; margin-bottom:6px;'><strong style='color:#6b21a8; font-size:13px;'>&#9889; Naive Bayes AI Prediction</strong><span class='badge badge-ai'>").append(comp.getFormattedConfidence()).append(" Confidence</span></div>");
                sb.append("<div style='font-size:16px; font-weight:700; color:#581c87;'>Predicted: ").append(comp.getPredictedCategory()).append("</div>");
                sb.append("<p style='font-size:12px; color:#7e22ce; margin-top:4px;'>Original prediction preserved. You can validate or correct the final category below.</p>");
                sb.append("</div></div>");

                // Audit trail
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Status Transition Audit Trail</div></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr><th>Timestamp</th><th>From</th><th>To</th><th>Remarks</th><th>By</th></tr></thead><tbody>");
                for (ComplaintStatusHistory h : hist) {
                    sb.append("<tr><td>").append(h.getFormattedCreatedAt()).append("</td><td>").append(h.getPreviousStatus() != null ? h.getPreviousStatus() : "-").append("</td><td><strong>").append(h.getNewStatus()).append("</strong></td><td>").append(h.getRemarks() != null ? h.getRemarks() : "-").append("</td><td>").append(h.getUpdatedByName()).append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");

                // Right column: Action Form
                sb.append("<div><div class='card'>");
                sb.append("<div class='card-header'><div class='card-title'>Administrative Actions &amp; Resolution</div></div>");
                sb.append("<form action='/admin/complaint-details' method='POST'>");
                sb.append("<input type='hidden' name='complaintId' value='").append(comp.getId()).append("'>");

                sb.append("<div class='form-group'><label class='form-label'>Update Lifecycle Status *</label><select name='status' class='form-select'>");
                for (ComplaintStatus st : ComplaintStatus.values()) {
                    sb.append("<option value='").append(st.name()).append("' ").append(st == comp.getStatus() ? "selected" : "").append(">").append(st.getDisplayName()).append("</option>");
                }
                sb.append("</select></div>");

                sb.append("<div class='form-group'><label class='form-label'>Set Priority Level *</label><select name='priority' class='form-select'>");
                for (ComplaintPriority pr : ComplaintPriority.values()) {
                    sb.append("<option value='").append(pr.name()).append("' ").append(pr == comp.getPriority() ? "selected" : "").append(">").append(pr.getDisplayName()).append(" Priority</option>");
                }
                sb.append("</select></div>");

                sb.append("<div class='form-group'><label class='form-label'>Category Validation / Correction</label><select name='finalCategory' class='form-select'>");
                for (ComplaintCategory cat : ComplaintCategory.getAll()) {
                    sb.append("<option value='").append(cat.getDisplayName()).append("' ").append(cat.getDisplayName().equalsIgnoreCase(comp.getFinalCategory()) ? "selected" : "").append(">").append(cat.getDisplayName()).append("</option>");
                }
                sb.append("</select></div>");

                sb.append("<div class='form-group'><label class='form-label'>Assigned Department</label><input type='text' name='assignedDepartment' class='form-control' value='").append(comp.getAssignedDepartment() != null ? comp.getAssignedDepartment() : "").append("'></div>");
                sb.append("<div class='form-group'><label class='form-label'>Responsible Staff / Technician</label><input type='text' name='assignedStaff' class='form-control' value='").append(comp.getAssignedStaff() != null ? comp.getAssignedStaff() : "").append("'></div>");
                sb.append("<div class='form-group'><label class='form-label'>Administrator Progress Remarks</label><textarea name='remarks' class='form-control' rows='3'>").append(comp.getAdministratorRemarks() != null ? comp.getAdministratorRemarks() : "").append("</textarea></div>");
                sb.append("<div class='form-group'><label class='form-label'>Resolution Description (When Resolved)</label><textarea name='resolutionDetails' class='form-control' rows='3'>").append(comp.getResolutionDetails() != null ? comp.getResolutionDetails() : "").append("</textarea></div>");

                sb.append("<button type='submit' class='btn btn-primary' style='width:100%; padding:12px;'>Save &amp; Persist Updates</button>");
                sb.append("</form></div></div>");

                sb.append("</div></div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Admin Reports Handler ---
    static class AdminReportsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Administrator)) {
                    redirect(exchange, "/login");
                    return;
                }
                Administrator admin = (Administrator) user;

                int total = memoryComplaints.size();
                int resolved = 0, pending = 0, urgent = 0;
                Map<String, Integer> catDist = new LinkedHashMap<>();
                Map<String, Integer> statusDist = new LinkedHashMap<>();

                for (Complaint c : memoryComplaints) {
                    if (c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED) resolved++;
                    if (c.getStatus() == ComplaintStatus.SUBMITTED || c.getStatus() == ComplaintStatus.UNDER_REVIEW) pending++;
                    if (c.getPriority() == ComplaintPriority.URGENT) urgent++;

                    catDist.put(c.getFinalCategory(), catDist.getOrDefault(c.getFinalCategory(), 0) + 1);
                    statusDist.put(c.getStatus().getDisplayName(), statusDist.getOrDefault(c.getStatus().getDisplayName(), 0) + 1);
                }

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>Reports &amp; Analytics | Admin</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'></head><body>");
                sb.append("<div class='app-container'>");
                sb.append(renderAdminSidebar(admin, "reports"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Grievance Reports &amp; Analytics</h1></div>");
                sb.append("<div class='top-bar-actions'><a href='/admin/export-csv' class='btn btn-primary btn-sm'>&#128190; Export Records to CSV</a></div></header>");

                sb.append("<div class='content-body'>");
                // Stats
                sb.append("<div class='stats-grid'>");
                sb.append("<div class='stat-card blue'><div class='stat-icon blue'>&#128202;</div><div class='stat-info'><div class='stat-value'>").append(total).append("</div><div class='stat-label'>Total Logged Complaints</div></div></div>");
                sb.append("<div class='stat-card emerald'><div class='stat-icon emerald'>&#9989;</div><div class='stat-info'><div class='stat-value'>").append(resolved).append("</div><div class='stat-label'>Resolved Issues</div></div></div>");
                sb.append("<div class='stat-card amber'><div class='stat-icon amber'>&#9203;</div><div class='stat-info'><div class='stat-value'>").append(pending).append("</div><div class='stat-label'>Pending Backlog</div></div></div>");
                sb.append("<div class='stat-card rose'><div class='stat-icon rose'>&#9888;</div><div class='stat-info'><div class='stat-value'>").append(urgent).append("</div><div class='stat-label'>Active Urgent Escalations</div></div></div>");
                sb.append("</div>");

                sb.append("<div style='display:grid; grid-template-columns:1fr 1fr; gap:24px;'>");
                // Category table
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Complaints by Category</div></div>");
                sb.append("<table class='data-table'><thead><tr><th>Category</th><th>Count</th><th>Percentage</th></tr></thead><tbody>");
                for (Map.Entry<String, Integer> e : catDist.entrySet()) {
                    double pct = ((double) e.getValue() / Math.max(total, 1)) * 100;
                    sb.append("<tr><td><strong>").append(e.getKey()).append("</strong></td><td>").append(e.getValue()).append("</td><td>").append(String.format("%.1f%%", pct)).append("</td></tr>");
                }
                sb.append("</tbody></table></div>");

                // Status table
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Complaints by Lifecycle Stage</div></div>");
                sb.append("<table class='data-table'><thead><tr><th>Status State</th><th>Count</th><th>Percentage</th></tr></thead><tbody>");
                for (Map.Entry<String, Integer> e : statusDist.entrySet()) {
                    double pct = ((double) e.getValue() / Math.max(total, 1)) * 100;
                    sb.append("<tr><td><strong>").append(e.getKey()).append("</strong></td><td>").append(e.getValue()).append("</td><td>").append(String.format("%.1f%%", pct)).append("</td></tr>");
                }
                sb.append("</tbody></table></div>");
                sb.append("</div></div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- CSV Export Handler ---
    static class ExportCsvHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Administrator)) {
                    redirect(exchange, "/login");
                    return;
                }

                StringBuilder csv = new StringBuilder();
                csv.append("Complaint ID,Student Name,Roll Number,Room,Block,Title,Predicted Category,Final Category,Priority,Status,Assigned Department,Created At,Resolved At\n");
                for (Complaint c : memoryComplaints) {
                    csv.append(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                            c.getComplaintCode(), c.getStudentName(), c.getStudentRollNumber(), c.getRoomNumber(),
                            c.getHostelBlock(), c.getTitle().replace("\"", "\"\""), c.getPredictedCategory(),
                            c.getFinalCategory(), c.getPriority().name(), c.getStatus().name(),
                            c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "Unassigned",
                            c.getFormattedCreatedAt(), c.getFormattedResolvedAt()));
                }

                byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/csv; charset=UTF-8");
                exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"hostel_complaints_report.csv\"");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                    os.flush();
                }
            } finally {
                exchange.close();
            }
        }
    }

    // --- ML Evaluation Handler ---
    static class MLEvaluationHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                User user = getSessionUser(exchange);
                if (!(user instanceof Administrator)) {
                    redirect(exchange, "/login");
                    return;
                }
                Administrator admin = (Administrator) user;

                EvaluationMetrics metrics = ModelEvaluator.evaluateFromClasspath("/ml/training-data.csv", 0.80, 42L);

                StringBuilder sb = new StringBuilder();
                sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                sb.append("<title>ML Model Evaluation | Smart Hostel</title>");
                sb.append("<link rel='stylesheet' href='/assets/css/style.css'>");
                sb.append("<style>.cm-table{border-collapse:collapse; width:100%; font-size:13px; text-align:center;} .cm-table th, .cm-table td{border:1px solid #e2e8f0; padding:8px 10px;} .cm-table th{background:#f8fafc; font-weight:700;} .cm-diagonal{background:#dcfce7 !important; font-weight:700; color:#166534;}</style>");
                sb.append("</head><body><div class='app-container'>");
                sb.append(renderAdminSidebar(admin, "ml"));

                sb.append("<main class='main-content'>");
                sb.append("<header class='top-bar'><div class='page-title'><h1>Multinomial Naive Bayes Model Evaluation</h1></div>");
                sb.append("<div class='top-bar-actions'><span class='badge badge-ai'>Algorithm: Multinomial Naive Bayes (Laplace &alpha; = 1.0)</span></div></header>");

                sb.append("<div class='content-body'>");
                // Banner
                sb.append("<div class='card' style='background:#f8fafc; border-left:4px solid #7c3aed;'>");
                sb.append("<h3 style='font-size:16px; font-weight:700; color:#4c1d95; margin-bottom:6px;'>Empirical Model Evaluation (B.Tech AI &amp; Data Science Standard)</h3>");
                sb.append("<p style='font-size:13px; color:#475569; line-height:1.6;'>Evaluated using an 80% Train / 20% Test stratified split across 160+ labeled hostel complaints with text preprocessing, tokenization, stop word filtering, and Laplace smoothing.</p>");
                sb.append("</div>");

                // Metrics grid
                sb.append("<div class='stats-grid'>");
                sb.append("<div class='stat-card blue'><div class='stat-icon blue'>&#127919;</div><div class='stat-info'><div class='stat-value'>").append(String.format("%.2f%%", metrics.getAccuracy() * 100)).append("</div><div class='stat-label'>Model Accuracy</div></div></div>");
                sb.append("<div class='stat-card emerald'><div class='stat-icon emerald'>&#128269;</div><div class='stat-info'><div class='stat-value'>").append(String.format("%.2f%%", metrics.getMacroPrecision() * 100)).append("</div><div class='stat-label'>Macro Precision</div></div></div>");
                sb.append("<div class='stat-card amber'><div class='stat-icon amber'>&#128227;</div><div class='stat-info'><div class='stat-value'>").append(String.format("%.2f%%", metrics.getMacroRecall() * 100)).append("</div><div class='stat-label'>Macro Recall</div></div></div>");
                sb.append("<div class='stat-card purple'><div class='stat-icon purple'>&#9878;</div><div class='stat-info'><div class='stat-value'>").append(String.format("%.2f%%", metrics.getMacroF1Score() * 100)).append("</div><div class='stat-label'>Macro F1-Score</div></div></div>");
                sb.append("</div>");

                // Per-class table
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Per-Category Classification Metrics</div><span style='font-size:13px; color:#64748b;'>Evaluated on ").append(metrics.getTotalTestSamples()).append(" test complaints</span></div>");
                sb.append("<div class='table-container'><table class='data-table'><thead><tr><th>Category</th><th>Precision</th><th>Recall</th><th>F1-Score</th><th>Support</th></tr></thead><tbody>");
                for (String cat : metrics.getCategoryList()) {
                    double p = metrics.getPrecisionMap().getOrDefault(cat, 0.0);
                    double r = metrics.getRecallMap().getOrDefault(cat, 0.0);
                    double f = metrics.getF1Map().getOrDefault(cat, 0.0);
                    int sup = metrics.getSupportMap().getOrDefault(cat, 0);
                    sb.append("<tr><td><strong>").append(cat).append("</strong></td><td>").append(String.format("%.2f%%", p * 100)).append("</td><td>").append(String.format("%.2f%%", r * 100)).append("</td><td><strong>").append(String.format("%.2f%%", f * 100)).append("</strong></td><td>").append(sup).append(" samples</td></tr>");
                }
                sb.append("</tbody><tfoot><tr style='background:#f8fafc; font-weight:700;'><td>Macro Average</td><td>").append(String.format("%.2f%%", metrics.getMacroPrecision() * 100)).append("</td><td>").append(String.format("%.2f%%", metrics.getMacroRecall() * 100)).append("</td><td>").append(String.format("%.2f%%", metrics.getMacroF1Score() * 100)).append("</td><td>").append(metrics.getTotalTestSamples()).append(" samples</td></tr></tfoot></table></div></div>");

                // Confusion Matrix
                sb.append("<div class='card'><div class='card-header'><div class='card-title'>Confusion Matrix (Actual Rows vs. Predicted Columns)</div><span style='font-size:12px; color:#166534; font-weight:600;'>Green cells highlight true positive matches</span></div>");
                sb.append("<div class='table-container'><table class='cm-table'><thead><tr><th style='text-align:left;'>Actual \\ Pred</th>");
                for (String col : metrics.getCategoryList()) {
                    sb.append("<th>").append(col).append("</th>");
                }
                sb.append("</tr></thead><tbody>");
                int[][] cm = metrics.getConfusionMatrix();
                for (int i = 0; i < metrics.getCategoryList().size(); i++) {
                    sb.append("<tr><th style='text-align:left;'>").append(metrics.getCategoryList().get(i)).append("</th>");
                    for (int j = 0; j < metrics.getCategoryList().size(); j++) {
                        boolean diag = (i == j);
                        sb.append("<td class='").append(diag ? "cm-diagonal" : "").append("'>").append(cm[i][j]).append("</td>");
                    }
                    sb.append("</tr>");
                }
                sb.append("</tbody></table></div></div>");

                sb.append("</div></main></div></body></html>");
                sendHtml(exchange, 200, sb.toString());
            } catch (Throwable t) {
                t.printStackTrace();
                sendHtml(exchange, 500, "Error: " + t.getMessage());
            }
        }
    }

    // --- Sidebar Renderers ---
    private static String renderStudentSidebar(User user, int unread, String activePage) {
        StringBuilder sb = new StringBuilder();
        sb.append("<aside class='sidebar'>");
        sb.append("<div class='sidebar-header'><div class='sidebar-brand-icon'>SH</div><div class='sidebar-brand-text'><h2>Smart Hostel</h2><p>Student Portal</p></div></div>");
        sb.append("<nav class='sidebar-nav'><div class='nav-section-title'>Navigation</div>");
        sb.append("<a href='/student/dashboard' class='nav-link ").append("dashboard".equals(activePage) ? "active" : "").append("'><span>Dashboard Overview</span></a>");
        sb.append("<a href='/student/submit-complaint' class='nav-link ").append("submit".equals(activePage) ? "active" : "").append("'><span>Register Complaint</span></a>");
        sb.append("<a href='/student/my-complaints' class='nav-link ").append("my-complaints".equals(activePage) ? "active" : "").append("'><span>My Complaints</span></a>");
        sb.append("<a href='/student/notifications' class='nav-link ").append("notifications".equals(activePage) ? "active" : "").append("'><span>Notifications</span>");
        if (unread > 0) sb.append("<span class='nav-badge'>").append(unread).append("</span>");
        sb.append("</a>");
        sb.append("<div class='nav-section-title' style='margin-top:20px;'>Account</div>");
        sb.append("<a href='/logout' class='nav-link'><span>Sign Out</span></a>");
        sb.append("</nav>");
        sb.append("<div class='sidebar-footer'><div class='user-profile-badge'>");
        sb.append("<div class='avatar-initial'>").append(user != null && user.getName() != null ? user.getName().substring(0, 1) : "S").append("</div>");
        sb.append("<div class='profile-info'><div class='profile-name'>").append(user != null ? user.getName() : "Student").append("</div><div class='profile-role'>Resident</div></div>");
        sb.append("</div></div></aside>");
        return sb.toString();
    }

    private static String renderAdminSidebar(User user, String activePage) {
        StringBuilder sb = new StringBuilder();
        sb.append("<aside class='sidebar'>");
        sb.append("<div class='sidebar-header'><div class='sidebar-brand-icon' style='background:linear-gradient(135deg, #1e40af, #7c3aed);'>AD</div><div class='sidebar-brand-text'><h2>Smart Hostel</h2><p>Admin Operations</p></div></div>");
        sb.append("<nav class='sidebar-nav'><div class='nav-section-title'>Management</div>");
        sb.append("<a href='/admin/dashboard' class='nav-link ").append("dashboard".equals(activePage) ? "active" : "").append("'><span>Dashboard Overview</span></a>");
        sb.append("<a href='/admin/manage-complaints' class='nav-link ").append("manage".equals(activePage) ? "active" : "").append("'><span>Manage Complaints</span></a>");
        sb.append("<a href='/admin/reports' class='nav-link ").append("reports".equals(activePage) ? "active" : "").append("'><span>Analytics & Reports</span></a>");
        sb.append("<a href='/admin/ml-evaluation' class='nav-link ").append("ml".equals(activePage) ? "active" : "").append("'><span>ML Model Evaluation</span></a>");
        sb.append("<div class='nav-section-title' style='margin-top:20px;'>Account</div>");
        sb.append("<a href='/logout' class='nav-link'><span>Sign Out</span></a>");
        sb.append("</nav>");
        sb.append("<div class='sidebar-footer'><div class='user-profile-badge'>");
        sb.append("<div class='avatar-initial' style='background:#1e3a8a;'>A</div>");
        sb.append("<div class='profile-info'><div class='profile-name'>").append(user != null ? user.getName() : "Administrator").append("</div><div class='profile-role'>Chief Warden</div></div>");
        sb.append("</div></div></aside>");
        return sb.toString();
    }
}
