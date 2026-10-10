<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Complaint" %>
<%@ page import="com.hostel.complaint.model.ComplaintCategory" %>
<%@ page import="com.hostel.complaint.model.ComplaintPriority" %>
<%@ page import="com.hostel.complaint.model.ComplaintStatus" %>
<%@ page import="com.hostel.complaint.model.ComplaintStatusHistory" %>
<%@ page import="java.util.List" %>
<%
    Complaint c = (Complaint) request.getAttribute("complaint");
    List<ComplaintStatusHistory> history = (List<ComplaintStatusHistory>) request.getAttribute("history");
    List<ComplaintCategory> categories = (List<ComplaintCategory>) request.getAttribute("categories");
    ComplaintStatus[] statuses = (ComplaintStatus[]) request.getAttribute("statuses");
    ComplaintPriority[] priorities = (ComplaintPriority[]) request.getAttribute("priorities");
    boolean isUpdated = request.getAttribute("isUpdated") != null && (Boolean) request.getAttribute("isUpdated");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Review Complaint <%= c != null ? c.getComplaintCode() : "" %> | Admin</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
    <style>
        .admin-edit-grid {
            display: grid;
            grid-template-columns: 1.2fr 1fr;
            gap: 24px;
        }
        @media (max-width: 900px) {
            .admin-edit-grid {
                grid-template-columns: 1fr;
            }
        }
    </style>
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
                <h1>Review &amp; Manage: <%= c != null ? c.getComplaintCode() : "" %></h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="btn btn-outline btn-sm">
                    &larr; Back to Directory
                </a>
            </div>
        </header>

        <div class="content-body">
            <% if (isUpdated) { %>
                <div class="alert alert-success">
                    &#9989; <strong>Success:</strong> Complaint record, department assignment, and status updated successfully in MySQL. Student notified.
                </div>
            <% } %>

            <div class="admin-edit-grid">
                <!-- Left: Read-Only Complaint Details & Audit Trail -->
                <div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Student Grievance Details</div>
                            <span class="badge <%= c.getStatus().getBadgeCssClass() %>">
                                <%= c.getStatus().getDisplayName() %>
                            </span>
                        </div>

                        <h3 style="font-size: 18px; font-weight: 700; color: #0f172a; margin-bottom: 12px;">
                            <%= c.getTitle() %>
                        </h3>

                        <div style="background: #f8fafc; border: 1px solid var(--border-color); border-radius: 8px; padding: 16px; margin-bottom: 20px; font-size: 14px; line-height: 1.7; white-space: pre-wrap;">
<%= c.getDescription() %>
                        </div>

                        <!-- Student Information Grid -->
                        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px; background: #f1f5f9; padding: 16px; border-radius: 8px; font-size: 13px; margin-bottom: 20px;">
                            <div><strong>Student Name:</strong> <%= c.getStudentName() %></div>
                            <div><strong>Roll Number:</strong> <%= c.getStudentRollNumber() %></div>
                            <div><strong>Hostel Location:</strong> <%= c.getHostelBlock() %> - Room <%= c.getRoomNumber() %></div>
                            <div><strong>Contact Email:</strong> <%= c.getStudentEmail() %></div>
                            <div><strong>Submission Time:</strong> <%= c.getFormattedCreatedAt() %></div>
                            <div><strong>Last Update:</strong> <%= c.getFormattedUpdatedAt() %></div>
                        </div>

                        <!-- AI Prediction Verification Box -->
                        <div style="background: #faf5ff; border: 1px solid #d8b4fe; border-radius: 10px; padding: 16px; margin-bottom: 20px;">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
                                <strong style="color: #6b21a8; font-size: 13px;">&#9889; Java Multinomial Naive Bayes Prediction</strong>
                                <span class="badge badge-ai"><%= c.getFormattedConfidence() %> Confidence</span>
                            </div>
                            <div style="font-size: 16px; font-weight: 700; color: #581c87;">
                                Predicted: <%= c.getPredictedCategory() %>
                            </div>
                            <p style="font-size: 12px; color: #7e22ce; margin-top: 4px;">
                                Original prediction preserved for model evaluation. You can review or correct the final category in the form.
                            </p>
                        </div>
                    </div>

                    <!-- Audit Trail History -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Status Transition Audit Trail</div>
                        </div>

                        <div class="table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Timestamp</th>
                                        <th>From</th>
                                        <th>To</th>
                                        <th>Remarks</th>
                                        <th>Updated By</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (history != null) { %>
                                        <% for (ComplaintStatusHistory h : history) { %>
                                            <tr>
                                                <td><%= h.getFormattedCreatedAt() %></td>
                                                <td><%= h.getPreviousStatus() != null ? h.getPreviousStatus() : "-" %></td>
                                                <td><strong><%= h.getNewStatus() %></strong></td>
                                                <td><%= h.getRemarks() != null ? h.getRemarks() : "-" %></td>
                                                <td><%= h.getUpdatedByName() != null ? h.getUpdatedByName() : "System" %></td>
                                            </tr>
                                        <% } %>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Right: Action Form for Admin Update -->
                <div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Administrative Actions &amp; Resolution</div>
                        </div>

                        <form action="<%= request.getContextPath() %>/admin/complaint-details" method="POST">
                            <input type="hidden" name="complaintId" value="<%= c.getId() %>">

                            <!-- Status Selection -->
                            <div class="form-group">
                                <label class="form-label" for="status">Update Lifecycle Status *</label>
                                <select id="status" name="status" class="form-select" required>
                                    <% for (ComplaintStatus st : statuses) { %>
                                        <option value="<%= st.name() %>" <%= st == c.getStatus() ? "selected" : "" %>>
                                            <%= st.getDisplayName() %> - <%= st.getDescription() %>
                                        </option>
                                    <% } %>
                                </select>
                            </div>

                            <!-- Priority Selection -->
                            <div class="form-group">
                                <label class="form-label" for="priority">Set Priority Level *</label>
                                <select id="priority" name="priority" class="form-select" required>
                                    <% for (ComplaintPriority pr : priorities) { %>
                                        <option value="<%= pr.name() %>" <%= pr == c.getPriority() ? "selected" : "" %>>
                                            <%= pr.getDisplayName() %> Priority
                                        </option>
                                    <% } %>
                                </select>
                            </div>

                            <!-- Category Correction -->
                            <div class="form-group">
                                <label class="form-label" for="finalCategory">Category Validation / Correction</label>
                                <select id="finalCategory" name="finalCategory" class="form-select">
                                    <% for (ComplaintCategory cat : categories) { %>
                                        <option value="<%= cat.getDisplayName() %>"
                                            <%= cat.getDisplayName().equalsIgnoreCase(c.getFinalCategory()) ? "selected" : "" %>>
                                            <%= cat.getDisplayName() %>
                                        </option>
                                    <% } %>
                                </select>
                                <small style="color: #64748b; font-size: 11px;">
                                    If Naive Bayes misclassified, select the correct category here.
                                </small>
                            </div>

                            <!-- Assigned Department -->
                            <div class="form-group">
                                <label class="form-label" for="assignedDepartment">Assigned Department</label>
                                <input type="text" id="assignedDepartment" name="assignedDepartment" class="form-control"
                                       value="<%= c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "" %>"
                                       placeholder="e.g. Electrical Maintenance">
                            </div>

                            <!-- Assigned Staff / Technician -->
                            <div class="form-group">
                                <label class="form-label" for="assignedStaff">Responsible Staff / Technician Name</label>
                                <input type="text" id="assignedStaff" name="assignedStaff" class="form-control"
                                       value="<%= c.getAssignedStaff() != null ? c.getAssignedStaff() : "" %>"
                                       placeholder="e.g. Technician Rajesh">
                            </div>

                            <!-- Progress Remarks -->
                            <div class="form-group">
                                <label class="form-label" for="remarks">Administrator Progress Remarks</label>
                                <textarea id="remarks" name="remarks" class="form-control" rows="3"
                                          placeholder="Enter internal inspection remarks, dispatched technician details, or parts requested..."><%= c.getAdministratorRemarks() != null ? c.getAdministratorRemarks() : "" %></textarea>
                            </div>

                            <!-- Resolution Details -->
                            <div class="form-group">
                                <label class="form-label" for="resolutionDetails">Resolution Summary (Required when Resolved)</label>
                                <textarea id="resolutionDetails" name="resolutionDetails" class="form-control" rows="3"
                                          placeholder="Describe actions taken to resolve the issue (e.g. replaced fan capacitor, fixed pipe leak)..."><%= c.getResolutionDetails() != null ? c.getResolutionDetails() : "" %></textarea>
                            </div>

                            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px;">
                                Save &amp; Persist Updates to MySQL
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
