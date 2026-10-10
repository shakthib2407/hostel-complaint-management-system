<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Student" %>
<%@ page import="com.hostel.complaint.model.Complaint" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    Student student = (Student) request.getAttribute("student");
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    int unreadNotifs = request.getAttribute("unreadNotifs") != null ? (Integer) request.getAttribute("unreadNotifs") : 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Dashboard | Smart Hostel Complaint System</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>

<div class="app-container">
    <!-- Sidebar -->
    <aside class="sidebar">
        <div class="sidebar-header">
            <div class="sidebar-brand-icon">SH</div>
            <div class="sidebar-brand-text">
                <h2>Smart Hostel</h2>
                <p>Student Portal</p>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section-title">Navigation</div>
            <a href="<%= request.getContextPath() %>/student/dashboard" class="nav-link active">
                <span>Dashboard Overview</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/submit-complaint" class="nav-link">
                <span>Register Complaint</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/my-complaints" class="nav-link">
                <span>My Complaints</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/notifications" class="nav-link">
                <span>Notifications</span>
                <% if (unreadNotifs > 0) { %>
                    <span class="nav-badge"><%= unreadNotifs %></span>
                <% } %>
            </a>

            <div class="nav-section-title" style="margin-top: 20px;">Account</div>
            <a href="<%= request.getContextPath() %>/logout" class="nav-link">
                <span>Sign Out</span>
            </a>
        </nav>

        <div class="sidebar-footer">
            <div class="user-profile-badge">
                <div class="avatar-initial"><%= student != null && student.getName() != null ? student.getName().substring(0, 1).toUpperCase() : "S" %></div>
                <div class="profile-info">
                    <div class="profile-name"><%= student != null ? student.getName() : "Student" %></div>
                    <div class="profile-role"><%= student != null ? student.getHostelBlock() + " - Rm " + student.getRoomNumber() : "" %></div>
                </div>
            </div>
        </div>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Student Dashboard</h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/student/submit-complaint" class="btn btn-primary btn-sm">
                    + Register Complaint
                </a>
            </div>
        </header>

        <div class="content-body">
            <!-- Welcome Banner -->
            <div class="card" style="background: linear-gradient(135deg, #1e40af, #3b82f6); color: white; border: none; margin-bottom: 24px;">
                <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px;">
                    <div>
                        <h2 style="font-size: 22px; font-weight: 700; margin-bottom: 6px;">
                            Welcome back, <%= student != null ? student.getName() : "Resident" %>!
                        </h2>
                        <p style="font-size: 14px; opacity: 0.9;">
                            Room <%= student != null ? student.getRoomNumber() : "" %>, <%= student != null ? student.getHostelBlock() : "" %> &bull; Roll: <%= student != null ? student.getStudentId() : "" %>
                        </p>
                    </div>
                    <div>
                        <a href="<%= request.getContextPath() %>/student/submit-complaint" class="btn" style="background: white; color: #1e40af; font-weight: 700;">
                            Submit New Complaint
                        </a>
                    </div>
                </div>
            </div>

            <!-- Summary KPI Cards -->
            <div class="stats-grid">
                <div class="stat-card blue">
                    <div class="stat-icon blue">&#128221;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("total") : 0 %></div>
                        <div class="stat-label">Total Submitted</div>
                    </div>
                </div>

                <div class="stat-card amber">
                    <div class="stat-icon amber">&#9203;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("pending") : 0 %></div>
                        <div class="stat-label">Pending Review</div>
                    </div>
                </div>

                <div class="stat-card purple">
                    <div class="stat-icon purple">&#9881;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("inProgress") : 0 %></div>
                        <div class="stat-label">In Progress</div>
                    </div>
                </div>

                <div class="stat-card emerald">
                    <div class="stat-icon emerald">&#9989;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("resolved") : 0 %></div>
                        <div class="stat-label">Resolved Issues</div>
                    </div>
                </div>
            </div>

            <!-- Recent Complaints Table -->
            <div class="card">
                <div class="card-header">
                    <div class="card-title">Recent Complaint History</div>
                    <a href="<%= request.getContextPath() %>/student/my-complaints" class="btn btn-outline btn-sm">
                        View All
                    </a>
                </div>

                <div class="table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Complaint ID</th>
                                <th>Complaint Title</th>
                                <th>Predicted Category</th>
                                <th>Final Category</th>
                                <th>Priority</th>
                                <th>Submitted Date</th>
                                <th>Current Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (complaints == null || complaints.isEmpty()) { %>
                                <tr>
                                    <td colspan="8" style="text-align: center; padding: 32px; color: #64748b;">
                                        No complaints submitted yet. Click <strong>Register Complaint</strong> to report any hostel issue.
                                    </td>
                                </tr>
                            <% } else { %>
                                <% for (Complaint c : complaints) { %>
                                    <tr>
                                        <td><strong><%= c.getComplaintCode() %></strong></td>
                                        <td><%= c.getTitle() %></td>
                                        <td>
                                            <span class="badge badge-ai" title="AI Predicted with <%= c.getFormattedConfidence() %> confidence">
                                                &#9889; <%= c.getPredictedCategory() %> (<%= c.getFormattedConfidence() %>)
                                            </span>
                                        </td>
                                        <td><%= c.getFinalCategory() %></td>
                                        <td>
                                            <span class="badge <%= c.getPriority().getBadgeCssClass() %>">
                                                <%= c.getPriority().getDisplayName() %>
                                            </span>
                                        </td>
                                        <td><%= c.getFormattedCreatedAt() %></td>
                                        <td>
                                            <span class="badge <%= c.getStatus().getBadgeCssClass() %>">
                                                <%= c.getStatus().getDisplayName() %>
                                            </span>
                                        </td>
                                        <td>
                                            <a href="<%= request.getContextPath() %>/student/complaint-details?id=<%= c.getId() %>"
                                               class="btn btn-secondary btn-sm">
                                                Track & Details &rarr;
                                            </a>
                                        </td>
                                    </tr>
                                <% } %>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
