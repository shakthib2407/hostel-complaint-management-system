<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Complaint" %>
<%@ page import="com.hostel.complaint.model.ComplaintStatus" %>
<%@ page import="com.hostel.complaint.model.ComplaintStatusHistory" %>
<%@ page import="java.util.List" %>
<%
    Complaint c = (Complaint) request.getAttribute("complaint");
    List<ComplaintStatusHistory> history = (List<ComplaintStatusHistory>) request.getAttribute("history");
    boolean isCreated = request.getAttribute("isCreated") != null && (Boolean) request.getAttribute("isCreated");

    // Ordered stages for visual timeline
    ComplaintStatus[] stages = {
        ComplaintStatus.SUBMITTED,
        ComplaintStatus.UNDER_REVIEW,
        ComplaintStatus.ASSIGNED,
        ComplaintStatus.IN_PROGRESS,
        ComplaintStatus.RESOLVED,
        ComplaintStatus.CLOSED
    };

    int currentStageIndex = 0;
    for (int i = 0; i < stages.length; i++) {
        if (stages[i] == c.getStatus()) {
            currentStageIndex = i;
            break;
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Track Complaint <%= c != null ? c.getComplaintCode() : "" %> | Smart Hostel</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
    <style>
        .details-grid {
            display: grid;
            grid-template-columns: 2fr 1fr;
            gap: 24px;
        }
        @media (max-width: 900px) {
            .details-grid {
                grid-template-columns: 1fr;
            }
        }
        .info-row {
            display: flex;
            justify-content: space-between;
            padding: 10px 0;
            border-bottom: 1px solid var(--border-light);
            font-size: 14px;
        }
        .info-label {
            color: var(--text-muted);
            font-weight: 500;
        }
        .info-value {
            font-weight: 600;
            color: var(--text-main);
            text-align: right;
        }
    </style>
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
    </aside>

    <!-- Main Content -->
    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Track Complaint: <%= c != null ? c.getComplaintCode() : "" %></h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/student/my-complaints" class="btn btn-outline btn-sm">
                    &larr; Back to My Complaints
                </a>
            </div>
        </header>

        <div class="content-body">
            <% if (isCreated) { %>
                <div class="alert alert-success">
                    &#9989; <strong>Success:</strong> Complaint has been registered successfully with ID 
                    <strong><%= c.getComplaintCode() %></strong>. Category predicted as <strong><%= c.getPredictedCategory() %></strong>!
                </div>
            <% } %>

            <!-- Visual Status Timeline -->
            <div class="card">
                <div class="card-header">
                    <div class="card-title">Complaint Resolution Lifecycle Timeline</div>
                    <span class="badge <%= c.getStatus().getBadgeCssClass() %>" style="font-size: 13px;">
                        Current State: <%= c.getStatus().getDisplayName() %>
                    </span>
                </div>

                <div class="status-timeline">
                    <% for (int i = 0; i < stages.length; i++) { 
                        ComplaintStatus st = stages[i];
                        boolean isDone = i < currentStageIndex;
                        boolean isCurrent = i == currentStageIndex;
                        String stepClass = isCurrent ? "active" : (isDone ? "completed" : "");
                    %>
                        <div class="timeline-step <%= stepClass %>">
                            <div class="timeline-dot">
                                <% if (isDone) { %>&#10003;<% } else { %><%= i + 1 %><% } %>
                            </div>
                            <div class="timeline-title"><%= st.getDisplayName() %></div>
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Details Two-Column Grid -->
            <div class="details-grid">
                <!-- Left: Description and Administrator Resolution Remarks -->
                <div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Complaint Information</div>
                            <span class="badge <%= c.getPriority().getBadgeCssClass() %>">
                                Priority: <%= c.getPriority().getDisplayName() %>
                            </span>
                        </div>

                        <h3 style="font-size: 18px; font-weight: 700; margin-bottom: 12px; color: #0f172a;">
                            <%= c.getTitle() %>
                        </h3>

                        <div style="background: #f8fafc; border: 1px solid var(--border-color); border-radius: 8px; padding: 16px; margin-bottom: 24px; white-space: pre-wrap; font-size: 14px; line-height: 1.7;">
<%= c.getDescription() %>
                        </div>

                        <!-- Administrator Progress Remarks -->
                        <div style="margin-bottom: 20px;">
                            <h4 style="font-size: 14px; font-weight: 700; color: #334155; margin-bottom: 8px;">
                                Administrator Progress Remarks:
                            </h4>
                            <div style="padding: 12px 16px; background: #eff6ff; border-left: 4px solid #2563eb; border-radius: 4px; font-size: 14px;">
                                <%= c.getAdministratorRemarks() != null && !c.getAdministratorRemarks().isEmpty() ? 
                                    c.getAdministratorRemarks() : "No administrative remarks recorded yet." %>
                            </div>
                        </div>

                        <!-- Final Resolution Details -->
                        <% if (c.getResolutionDetails() != null && !c.getResolutionDetails().isEmpty()) { %>
                            <div style="margin-bottom: 20px;">
                                <h4 style="font-size: 14px; font-weight: 700; color: #065f46; margin-bottom: 8px;">
                                    Final Resolution Description:
                                </h4>
                                <div style="padding: 12px 16px; background: #ecfdf5; border-left: 4px solid #059669; border-radius: 4px; font-size: 14px; color: #064e3b;">
                                    <%= c.getResolutionDetails() %>
                                </div>
                            </div>
                        <% } %>
                    </div>

                    <!-- Status History Audit Trail -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Status Transition Audit History</div>
                        </div>

                        <div class="table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Timestamp</th>
                                        <th>Previous Status</th>
                                        <th>New Status</th>
                                        <th>Remarks</th>
                                        <th>Updated By</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (history == null || history.isEmpty()) { %>
                                        <tr><td colspan="5" style="text-align: center; color: #64748b;">No history records available.</td></tr>
                                    <% } else { %>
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

                <!-- Right: Metadata and ML Predictor Info -->
                <div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Metadata & Categorization</div>
                        </div>

                        <!-- Machine Learning Categorization Card Box -->
                        <div style="background: #faf5ff; border: 1px solid #e9d5ff; border-radius: 10px; padding: 16px; margin-bottom: 16px;">
                            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px;">
                                <span style="font-size: 12px; font-weight: 700; color: #6b21a8; text-transform: uppercase;">
                                    &#9889; Naive Bayes Model
                                </span>
                                <span class="badge badge-ai"><%= c.getFormattedConfidence() %> Conf.</span>
                            </div>
                            <div style="font-size: 16px; font-weight: 700; color: #581c87; margin-bottom: 4px;">
                                <%= c.getPredictedCategory() %>
                            </div>
                            <p style="font-size: 12px; color: #7e22ce;">
                                Automatically classified from the textual complaint description via Multinomial Naive Bayes.
                            </p>
                        </div>

                        <div class="info-row">
                            <span class="info-label">Complaint Code</span>
                            <span class="info-value"><%= c.getComplaintCode() %></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Final Category</span>
                            <span class="info-value"><%= c.getFinalCategory() %></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Assigned Department</span>
                            <span class="info-value"><%= c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "Under Routing" %></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Hostel Location</span>
                            <span class="info-value"><%= c.getHostelBlock() %> - Rm <%= c.getRoomNumber() %></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Submitted On</span>
                            <span class="info-value"><%= c.getFormattedCreatedAt() %></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Last Updated</span>
                            <span class="info-value"><%= c.getFormattedUpdatedAt() %></span>
                        </div>
                        <% if (c.getResolvedAt() != null) { %>
                            <div class="info-row">
                                <span class="info-label">Resolved On</span>
                                <span class="info-value" style="color: #059669;"><%= c.getFormattedResolvedAt() %></span>
                            </div>
                        <% } %>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
