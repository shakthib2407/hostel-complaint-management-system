<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Notification" %>
<%@ page import="com.hostel.complaint.model.User" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) request.getAttribute("user");
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    int unreadCount = request.getAttribute("unreadCount") != null ? (Integer) request.getAttribute("unreadCount") : 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>In-App Notifications | Smart Hostel</title>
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
            <a href="<%= request.getContextPath() %>/student/my-complaints" class="nav-link">
                <span>My Complaints</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/notifications" class="nav-link active">
                <span>Notifications</span>
                <% if (unreadCount > 0) { %>
                    <span class="nav-badge"><%= unreadCount %></span>
                <% } %>
            </a>

            <div class="nav-section-title" style="margin-top: 20px;">Account</div>
            <a href="<%= request.getContextPath() %>/logout" class="nav-link">
                <span>Sign Out</span>
            </a>
        </nav>
    </aside>

    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Notification Alerts</h1>
            </div>
            <div class="top-bar-actions">
                <form action="<%= request.getContextPath() %>/notifications/mark-all-read" method="POST" style="display: inline;">
                    <button type="submit" class="btn btn-secondary btn-sm">
                        Mark All as Read
                    </button>
                </form>
            </div>
        </header>

        <div class="content-body" style="max-width: 800px; margin: 0 auto;">
            <div class="card">
                <div class="card-header">
                    <div class="card-title">Recent In-App Activity & Status Updates</div>
                    <span class="badge badge-submitted"><%= unreadCount %> Unread</span>
                </div>

                <% if (notifications == null || notifications.isEmpty()) { %>
                    <div style="text-align: center; padding: 40px; color: #64748b;">
                        No notifications received yet.
                    </div>
                <% } else { %>
                    <div style="display: flex; flex-direction: column; gap: 12px;">
                        <% for (Notification n : notifications) { %>
                            <div style="padding: 16px; border-radius: 10px; border: 1px solid <%= n.isRead() ? "#e2e8f0" : "#93c5fd" %>; background: <%= n.isRead() ? "#ffffff" : "#eff6ff" %>; display: flex; justify-content: space-between; align-items: center; gap: 16px;">
                                <div>
                                    <div style="font-size: 14px; color: #0f172a; margin-bottom: 4px; font-weight: <%= n.isRead() ? "500" : "600" %>;">
                                        <%= n.getMessage() %>
                                    </div>
                                    <div style="font-size: 12px; color: #64748b;">
                                        <%= n.getFormattedCreatedAt() %>
                                    </div>
                                </div>
                                <div>
                                    <% if (n.getComplaintId() != null) { %>
                                        <a href="<%= request.getContextPath() %>/student/complaint-details?id=<%= n.getComplaintId() %>" class="btn btn-secondary btn-sm">
                                            View
                                        </a>
                                    <% } %>
                                </div>
                            </div>
                        <% } %>
                    </div>
                <% } %>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
