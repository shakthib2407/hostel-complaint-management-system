<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Student" %>
<%@ page import="com.hostel.complaint.model.Complaint" %>
<%@ page import="java.util.List" %>
<%
    Student student = (Student) request.getAttribute("student");
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Complaints | Smart Hostel Complaint System</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>

<div class="app-container">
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
            <a href="<%= request.getContextPath() %>/student/dashboard" class="nav-link">
                <span>Dashboard Overview</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/submit-complaint" class="nav-link">
                <span>Register Complaint</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/my-complaints" class="nav-link active">
                <span>My Complaints</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/notifications" class="nav-link">
                <span>Notifications</span>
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

    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>My Submitted Complaints</h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/student/submit-complaint" class="btn btn-primary btn-sm">
                    + Register New Complaint
                </a>
            </div>
        </header>

        <div class="content-body">
            <div class="card">
                <div class="card-header">
                    <div class="card-title">All Grievances Registered by You</div>
                </div>

                <div class="table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Complaint ID</th>
                                <th>Complaint Title</th>
                                <th>AI Predicted Category</th>
                                <th>Final Category</th>
                                <th>Priority</th>
                                <th>Submission Date</th>
                                <th>Assigned Department</th>
                                <th>Current Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (complaints == null || complaints.isEmpty()) { %>
                                <tr>
                                    <td colspan="9" style="text-align: center; padding: 36px; color: #64748b;">
                                        No complaints found in your account history.
                                    </td>
                                </tr>
                            <% } else { %>
                                <% for (Complaint c : complaints) { %>
                                    <tr>
                                        <td><strong><%= c.getComplaintCode() %></strong></td>
                                        <td><%= c.getTitle() %></td>
                                        <td>
                                            <span class="badge badge-ai" title="Predicted with <%= c.getFormattedConfidence() %>">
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
                                        <td><%= c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "-" %></td>
                                        <td>
                                            <span class="badge <%= c.getStatus().getBadgeCssClass() %>">
                                                <%= c.getStatus().getDisplayName() %>
                                            </span>
                                        </td>
                                        <td>
                                            <a href="<%= request.getContextPath() %>/student/complaint-details?id=<%= c.getId() %>"
                                               class="btn btn-secondary btn-sm">
                                                Track &rarr;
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
