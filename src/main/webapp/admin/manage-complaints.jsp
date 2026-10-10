<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Complaint" %>
<%@ page import="com.hostel.complaint.model.ComplaintCategory" %>
<%@ page import="com.hostel.complaint.model.ComplaintPriority" %>
<%@ page import="com.hostel.complaint.model.ComplaintStatus" %>
<%@ page import="java.util.List" %>
<%
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
    List<ComplaintCategory> categories = (List<ComplaintCategory>) request.getAttribute("categories");
    ComplaintStatus[] statuses = (ComplaintStatus[]) request.getAttribute("statuses");
    ComplaintPriority[] priorities = (ComplaintPriority[]) request.getAttribute("priorities");

    String search = request.getAttribute("search") != null ? (String) request.getAttribute("search") : "";
    String selectedCategory = (String) request.getAttribute("selectedCategory");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String selectedPriority = (String) request.getAttribute("selectedPriority");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Complaints | Smart Hostel Admin</title>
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
            <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="nav-link active">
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
    </aside>

    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Complaint Management Directory</h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/admin/export-csv" class="btn btn-secondary btn-sm">
                    &#128190; Export to CSV
                </a>
            </div>
        </header>

        <div class="content-body">
            <!-- Search & Filters Bar -->
            <form action="<%= request.getContextPath() %>/admin/manage-complaints" method="GET" class="filter-bar">
                <input type="text" name="search" class="form-control search-input"
                       placeholder="Search by ID, student name, roll number, or room..."
                       value="<%= search %>">

                <!-- Category Filter -->
                <select name="category" class="form-select" style="width: auto; min-width: 150px;">
                    <option value="ALL">All Categories</option>
                    <% if (categories != null) { %>
                        <% for (ComplaintCategory cat : categories) { %>
                            <option value="<%= cat.getDisplayName() %>"
                                <%= cat.getDisplayName().equalsIgnoreCase(selectedCategory) ? "selected" : "" %>>
                                <%= cat.getDisplayName() %>
                            </option>
                        <% } %>
                    <% } %>
                </select>

                <!-- Status Filter -->
                <select name="status" class="form-select" style="width: auto; min-width: 140px;">
                    <option value="ALL">All Statuses</option>
                    <% if (statuses != null) { %>
                        <% for (ComplaintStatus st : statuses) { %>
                            <option value="<%= st.name() %>"
                                <%= st.name().equalsIgnoreCase(selectedStatus) ? "selected" : "" %>>
                                <%= st.getDisplayName() %>
                            </option>
                        <% } %>
                    <% } %>
                </select>

                <!-- Priority Filter -->
                <select name="priority" class="form-select" style="width: auto; min-width: 130px;">
                    <option value="ALL">All Priorities</option>
                    <% if (priorities != null) { %>
                        <% for (ComplaintPriority pr : priorities) { %>
                            <option value="<%= pr.name() %>"
                                <%= pr.name().equalsIgnoreCase(selectedPriority) ? "selected" : "" %>>
                                <%= pr.getDisplayName() %>
                            </option>
                        <% } %>
                    <% } %>
                </select>

                <button type="submit" class="btn btn-primary btn-sm">
                    Apply Filter
                </button>
                <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="btn btn-outline btn-sm">
                    Reset
                </a>
            </form>

            <!-- Complaints Table -->
            <div class="card">
                <div class="card-header">
                    <div class="card-title">
                        Complaints List (<%= complaints != null ? complaints.size() : 0 %> records found)
                    </div>
                </div>

                <div class="table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Complaint ID</th>
                                <th>Student Details</th>
                                <th>Room & Block</th>
                                <th>Complaint Title</th>
                                <th>AI Predicted</th>
                                <th>Final Category</th>
                                <th>Priority</th>
                                <th>Date</th>
                                <th>Department</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (complaints == null || complaints.isEmpty()) { %>
                                <tr>
                                    <td colspan="11" style="text-align: center; color: #64748b; padding: 36px;">
                                        No complaints match the specified search or filter criteria.
                                    </td>
                                </tr>
                            <% } else { %>
                                <% for (Complaint c : complaints) { %>
                                    <tr>
                                        <td><strong><%= c.getComplaintCode() %></strong></td>
                                        <td>
                                            <div style="font-weight: 600;"><%= c.getStudentName() %></div>
                                            <div style="font-size: 11px; color: #64748b;"><%= c.getStudentRollNumber() %></div>
                                        </td>
                                        <td><%= c.getHostelBlock() %> - Rm <%= c.getRoomNumber() %></td>
                                        <td style="max-width: 220px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" title="<%= c.getTitle() %>">
                                            <%= c.getTitle() %>
                                        </td>
                                        <td>
                                            <span class="badge badge-ai" title="Classifier posterior: <%= c.getFormattedConfidence() %>">
                                                &#9889; <%= c.getPredictedCategory() %>
                                            </span>
                                        </td>
                                        <td><strong><%= c.getFinalCategory() %></strong></td>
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
                                            <a href="<%= request.getContextPath() %>/admin/complaint-details?id=<%= c.getId() %>"
                                               class="btn btn-primary btn-sm">
                                                Review &amp; Resolve &rarr;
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
