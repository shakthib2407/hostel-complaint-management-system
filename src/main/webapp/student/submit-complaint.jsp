<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.model.Student" %>
<%@ page import="com.hostel.complaint.model.ComplaintCategory" %>
<%@ page import="java.util.List" %>
<%
    Student student = (Student) request.getAttribute("student");
    List<ComplaintCategory> categories = (List<ComplaintCategory>) request.getAttribute("categories");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register Complaint | Smart Hostel Complaint System</title>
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
            <a href="<%= request.getContextPath() %>/student/dashboard" class="nav-link">
                <span>Dashboard Overview</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/submit-complaint" class="nav-link active">
                <span>Register Complaint</span>
            </a>
            <a href="<%= request.getContextPath() %>/student/my-complaints" class="nav-link">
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

    <!-- Main Content -->
    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Register Hostel Complaint</h1>
            </div>
            <div class="top-bar-actions">
                <a href="<%= request.getContextPath() %>/student/dashboard" class="btn btn-outline btn-sm">
                    &larr; Back to Dashboard
                </a>
            </div>
        </header>

        <div class="content-body" style="max-width: 860px; margin: 0 auto;">
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger">
                    <strong>Validation Error:</strong> <%= request.getAttribute("errorMessage") %>
                </div>
            <% } %>

            <div class="card">
                <div class="card-header">
                    <div class="card-title">New Complaint Submission Form</div>
                    <span class="badge badge-ai">&#9889; Multinomial Naive Bayes AI Categorization</span>
                </div>

                <form action="<%= request.getContextPath() %>/student/submit-complaint" method="POST">
                    <!-- Title -->
                    <div class="form-group">
                        <label class="form-label" for="title">Complaint Summary / Title *</label>
                        <input type="text" id="title" name="title" class="form-control"
                               placeholder="e.g. Ceiling fan speed regulator is sparking and fan not spinning"
                               value="<%= request.getAttribute("enteredTitle") != null ? request.getAttribute("enteredTitle") : "" %>"
                               required minlength="5" maxlength="200">
                        <small style="color: #64748b; font-size: 12px;">Summarize the grievance in a concise sentence.</small>
                    </div>

                    <!-- Description -->
                    <div class="form-group">
                        <label class="form-label" for="description">Detailed Description *</label>
                        <textarea id="description" name="description" class="form-control" rows="5"
                                  placeholder="Provide exact details of what is damaged or malfunctioning, when it started, and current state..."
                                  required minlength="10" maxlength="2000"><%= request.getAttribute("enteredDescription") != null ? request.getAttribute("enteredDescription") : "" %></textarea>
                        <div style="display: flex; justify-content: space-between; font-size: 12px; color: #64748b; margin-top: 4px;">
                            <span>The text will be processed by the Java Naive Bayes algorithm to predict the appropriate department.</span>
                            <span><span id="char-count">0</span> / 2000 chars</span>
                        </div>
                    </div>

                    <!-- Category with AI Auto-Detect option -->
                    <div class="form-group">
                        <label class="form-label" for="category">Category Selection</label>
                        <select id="category" name="category" class="form-select">
                            <option value="AUTO" selected>
                                &#10024; Auto-Detect via AI (Multinomial Naive Bayes) - Recommended
                            </option>
                            <% if (categories != null) { %>
                                <% for (ComplaintCategory cat : categories) { %>
                                    <option value="<%= cat.getDisplayName() %>">
                                        <%= cat.getDisplayName() %> (Dept: <%= cat.getDefaultDepartment() %>)
                                    </option>
                                <% } %>
                            <% } %>
                        </select>
                        <small style="color: #64748b; font-size: 12px;">
                            If set to Auto-Detect, our Java NLP model predicts the category and assigns the corresponding maintenance team automatically.
                        </small>
                    </div>

                    <!-- Block and Room info (prefilled from student profile) -->
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
                        <div class="form-group">
                            <label class="form-label" for="hostelBlock">Hostel Block *</label>
                            <input type="text" id="hostelBlock" name="hostelBlock" class="form-control"
                                   value="<%= student != null && student.getHostelBlock() != null ? student.getHostelBlock() : "Block A" %>" required>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="roomNumber">Room Number *</label>
                            <input type="text" id="roomNumber" name="roomNumber" class="form-control"
                                   value="<%= student != null && student.getRoomNumber() != null ? student.getRoomNumber() : "" %>" required>
                        </div>
                    </div>

                    <!-- Optional Attachment Note -->
                    <div class="form-group">
                        <label class="form-label" for="attachment">Photo Attachment Note / File Reference (Optional)</label>
                        <input type="text" id="attachment" name="attachment" class="form-control"
                               placeholder="e.g. photo_switch_spark.jpg or leave blank">
                    </div>

                    <!-- Action Buttons -->
                    <div style="display: flex; gap: 12px; margin-top: 28px;">
                        <button type="submit" class="btn btn-primary" style="padding: 12px 24px;">
                            Submit Complaint & Run AI Prediction
                        </button>
                        <a href="<%= request.getContextPath() %>/student/dashboard" class="btn btn-secondary">
                            Cancel
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
