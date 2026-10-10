<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<%
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    Map<String, Integer> categoryDist = (Map<String, Integer>) request.getAttribute("categoryDist");
    Map<String, Integer> statusDist = (Map<String, Integer>) request.getAttribute("statusDist");
    Map<String, Integer> monthlyTrend = (Map<String, Integer>) request.getAttribute("monthlyTrend");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reports &amp; Analytics | Smart Hostel Admin</title>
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
            <a href="<%= request.getContextPath() %>/admin/dashboard" class="nav-link">
                <span>Dashboard Overview</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="nav-link">
                <span>Manage Complaints</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/reports" class="nav-link active">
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
    </aside>

    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Grievance Reports &amp; Analytics</h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/admin/export-csv" class="btn btn-primary btn-sm">
                    &#128190; Export All Records to CSV
                </a>
            </div>
        </header>

        <div class="content-body">
            <!-- Analytics Summary KPIs -->
            <div class="stats-grid">
                <div class="stat-card blue">
                    <div class="stat-icon blue">&#128202;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("total") : 0 %></div>
                        <div class="stat-label">Total Logged Complaints</div>
                    </div>
                </div>

                <div class="stat-card emerald">
                    <div class="stat-icon emerald">&#9989;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("resolved") : 0 %></div>
                        <div class="stat-label">Resolved Issues</div>
                    </div>
                </div>

                <div class="stat-card amber">
                    <div class="stat-icon amber">&#9203;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("pending") : 0 %></div>
                        <div class="stat-label">Pending Backlog</div>
                    </div>
                </div>

                <div class="stat-card rose">
                    <div class="stat-icon rose">&#9888;</div>
                    <div class="stat-info">
                        <div class="stat-value"><%= stats != null ? stats.get("urgent") : 0 %></div>
                        <div class="stat-label">Active Urgent Escalations</div>
                    </div>
                </div>
            </div>

            <!-- Breakdown Tables Grid -->
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 24px;">
                <!-- Category Breakdown Table -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">Complaints by Category</div>
                    </div>

                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Category Name</th>
                                <th>Total Complaints</th>
                                <th>Percentage</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% 
                                int grandTotal = (stats != null && stats.get("total") != null) ? stats.get("total") : 1;
                                if (grandTotal == 0) grandTotal = 1;
                                if (categoryDist != null) {
                                    for (Map.Entry<String, Integer> e : categoryDist.entrySet()) {
                                        double pct = ((double) e.getValue() / grandTotal) * 100;
                            %>
                                <tr>
                                    <td><strong><%= e.getKey() %></strong></td>
                                    <td><%= e.getValue() %></td>
                                    <td><%= String.format("%.1f%%", pct) %></td>
                                </tr>
                            <%      }
                                } 
                            %>
                        </tbody>
                    </table>
                </div>

                <!-- Status Workflow Breakdown Table -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">Complaints by Lifecycle Stage</div>
                    </div>

                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Status State</th>
                                <th>Count</th>
                                <th>Share</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% 
                                if (statusDist != null) {
                                    for (Map.Entry<String, Integer> e : statusDist.entrySet()) {
                                        double pct = ((double) e.getValue() / grandTotal) * 100;
                            %>
                                <tr>
                                    <td><strong><%= e.getKey() %></strong></td>
                                    <td><%= e.getValue() %></td>
                                    <td><%= String.format("%.1f%%", pct) %></td>
                                </tr>
                            <%      }
                                } 
                            %>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Monthly Volume Distribution -->
            <div class="card" style="margin-top: 24px;">
                <div class="card-header">
                    <div class="card-title">Recent Monthly Intake Trend</div>
                </div>

                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Month</th>
                            <th>Complaint Count</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (monthlyTrend != null) {
                            for (Map.Entry<String, Integer> e : monthlyTrend.entrySet()) { %>
                                <tr>
                                    <td><%= e.getKey() %></td>
                                    <td><strong><%= e.getValue() %></strong></td>
                                </tr>
                        <%  }
                        } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
