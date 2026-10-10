<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Administrator" %>
<%@ page import="com.hostel.complaint.model.Complaint" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    Administrator admin = (Administrator) request.getAttribute("admin");
    List<Complaint> recentComplaints = (List<Complaint>) request.getAttribute("recentComplaints");
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    Map<String, Integer> categoryDist = (Map<String, Integer>) request.getAttribute("categoryDist");
    Map<String, Integer> statusDist = (Map<String, Integer>) request.getAttribute("statusDist");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Administrator Dashboard | Smart Hostel Complaint System</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>

<div class="app-container">
    <!-- Admin Sidebar -->
    <aside class="sidebar">
        <div class="sidebar-header">
            <div class="sidebar-brand-icon" style="background: linear-gradient(135deg, #1e40af, #7c3aed);">AD</div>
            <div class="sidebar-brand-text">
                <h2>Smart Hostel</h2>
                <p>Admin Operations</p>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section-title">Management</div>
            <a href="<%= request.getContextPath() %>/admin/dashboard" class="nav-link active">
                <span>Dashboard Overview</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="nav-link">
                <span>Manage Complaints</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/reports" class="nav-link">
                <span>Analytics & Reports</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/ml-evaluation" class="nav-link">
                <span>ML Model Evaluation</span>
            </a>

            <div class="nav-section-title" style="margin-top: 20px;">Account</div>
            <a href="<%= request.getContextPath() %>/logout" class="nav-link">
                <span>Sign Out</span>
            </a>
        </nav>

        <div class="sidebar-footer">
            <div class="user-profile-badge">
                <div class="avatar-initial" style="background: #1e3a8a;">A</div>
                <div class="profile-info">
                    <div class="profile-name"><%= admin != null ? admin.getName() : "Administrator" %></div>
                    <div class="profile-role">Chief Warden / Management</div>
                </div>
            </div>
        </div>
    </aside>

    <!-- Main Content Area -->
    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Administrator Central Operations</h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="btn btn-primary btn-sm">
                    View All Complaints &rarr;
                </a>
            </div>
        </header>

        <div class="content-body">
            <!-- 6 KPI Metrics Cards -->
            <div class="stats-grid" style="grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));">
                <div class="stat-card blue">
                    <div class="stat-icon blue">&#128203;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("total") : 0 %></div>
                        <div class="stat-label">Total Logged</div>
                    </div>
                </div>

                <div class="stat-card amber">
                    <div class="stat-icon amber">&#127381;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("newComplaints") : 0 %></div>
                        <div class="stat-label">New Submitted</div>
                    </div>
                </div>

                <div class="stat-card blue">
                    <div class="stat-icon blue">&#128065;</div>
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
                        <div class="stat-label">Resolved</div>
                    </div>
                </div>

                <div class="stat-card rose">
                    <div class="stat-icon rose">&#9888;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("urgent") : 0 %></div>
                        <div class="stat-label">Urgent Priority</div>
                    </div>
                </div>
            </div>

            <!-- Distribution Charts Grid -->
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 24px; margin-bottom: 24px;">
                <!-- Category Distribution Donut Chart -->
                <div class="card" style="margin-bottom: 0;">
                    <div class="card-header">
                        <div class="card-title">Complaints by Category (AI Predicted)</div>
                    </div>
                    <div style="display: flex; justify-content: center; align-items: center; min-height: 240px;">
                        <canvas id="categoryChart" width="280" height="240"></canvas>
                    </div>
                </div>

                <!-- Status Distribution Bar Chart -->
                <div class="card" style="margin-bottom: 0;">
                    <div class="card-header">
                        <div class="card-title">Resolution Workflow Statuses</div>
                    </div>
                    <div style="display: flex; justify-content: center; align-items: center; min-height: 240px;">
                        <canvas id="statusChart" width="340" height="240"></canvas>
                    </div>
                </div>
            </div>

            <!-- Recent Complaints Table -->
            <div class="card">
                <div class="card-header">
                    <div class="card-title">Recent Student Complaints</div>
                    <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="btn btn-outline btn-sm">
                        View All
                    </a>
                </div>

                <div class="table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Complaint ID</th>
                                <th>Student Name</th>
                                <th>Room / Block</th>
                                <th>Complaint Title</th>
                                <th>AI Predicted Category</th>
                                <th>Priority</th>
                                <th>Assigned Department</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (recentComplaints == null || recentComplaints.isEmpty()) { %>
                                <tr><td colspan="9" style="text-align: center; color: #64748b; padding: 24px;">No complaints registered yet.</td></tr>
                            <% } else { %>
                                <% for (Complaint c : recentComplaints) { %>
                                    <tr>
                                        <td><strong><%= c.getComplaintCode() %></strong></td>
                                        <td><%= c.getStudentName() %></td>
                                        <td><%= c.getHostelBlock() %> - Rm <%= c.getRoomNumber() %></td>
                                        <td><%= c.getTitle() %></td>
                                        <td>
                                            <span class="badge badge-ai">
                                                &#9889; <%= c.getPredictedCategory() %> (<%= c.getFormattedConfidence() %>)
                                            </span>
                                        </td>
                                        <td>
                                            <span class="badge <%= c.getPriority().getBadgeCssClass() %>">
                                                <%= c.getPriority().getDisplayName() %>
                                            </span>
                                        </td>
                                        <td><%= c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "Unassigned" %></td>
                                        <td>
                                            <span class="badge <%= c.getStatus().getBadgeCssClass() %>">
                                                <%= c.getStatus().getDisplayName() %>
                                            </span>
                                        </td>
                                        <td>
                                            <a href="<%= request.getContextPath() %>/admin/complaint-details?id=<%= c.getId() %>"
                                               class="btn btn-primary btn-sm">
                                                Review &rarr;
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

<script src="<%= request.getContextPath() %>/assets/js/charts.js"></script>
<script>
    document.addEventListener('DOMContentLoaded', function () {
        // Render Category Donut Chart
        const catData = {
            <% if (categoryDist != null) { 
                for (Map.Entry<String, Integer> e : categoryDist.entrySet()) { %>
                    "<%= e.getKey() %>": <%= e.getValue() %>,
            <%  } } %>
        };
        HostelCharts.renderDonutChart('categoryChart', catData);

        // Render Status Bar Chart
        const statusData = {
            <% if (statusDist != null) { 
                for (Map.Entry<String, Integer> e : statusDist.entrySet()) { %>
                    "<%= e.getKey() %>": <%= e.getValue() %>,
            <%  } } %>
        };
        HostelCharts.renderBarChart('statusChart', statusData);
    });
</script>
</body>
</html>
