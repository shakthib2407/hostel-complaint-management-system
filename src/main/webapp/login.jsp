<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Smart Hostel Complaint Management System</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
    <style>
        body {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            background: radial-gradient(circle at 10% 20%, #1e3a8a 0%, #0f172a 90%);
            padding: 20px;
        }
        .login-wrapper {
            width: 100%;
            max-width: 460px;
        }
        .login-card {
            background: #ffffff;
            border-radius: 18px;
            box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.35);
            padding: 36px 32px;
            border: 1px solid rgba(255, 255, 255, 0.1);
        }
        .login-header {
            text-align: center;
            margin-bottom: 28px;
        }
        .login-badge {
            display: inline-block;
            background: #eff6ff;
            color: #1d4ed8;
            font-size: 11px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 1px;
            padding: 5px 12px;
            border-radius: 9999px;
            margin-bottom: 12px;
            border: 1px solid #bfdbfe;
        }
        .login-header h1 {
            font-size: 22px;
            font-weight: 800;
            color: #0f172a;
            letter-spacing: -0.5px;
            margin-bottom: 6px;
        }
        .login-header p {
            font-size: 13px;
            color: #64748b;
        }
        .role-selector {
            display: flex;
            background: #f1f5f9;
            padding: 4px;
            border-radius: 12px;
            margin-bottom: 24px;
        }
        .role-option {
            flex: 1;
            text-align: center;
        }
        .role-option input[type="radio"] {
            display: none;
        }
        .role-option label {
            display: block;
            padding: 8px 12px;
            font-size: 13px;
            font-weight: 600;
            color: #64748b;
            border-radius: 9px;
            cursor: pointer;
            transition: all 0.2s ease;
        }
        .role-option input[type="radio"]:checked + label {
            background: #ffffff;
            color: #1e40af;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
        }
        .demo-helpers {
            margin-top: 24px;
            padding-top: 20px;
            border-top: 1px dashed #e2e8f0;
            text-align: center;
        }
        .demo-helpers p {
            font-size: 12px;
            color: #64748b;
            margin-bottom: 10px;
            font-weight: 500;
        }
        .demo-btns {
            display: flex;
            gap: 8px;
            justify-content: center;
        }
    </style>
</head>
<body>

<div class="login-wrapper">
    <div class="login-card">
        <div class="login-header">
            <span class="login-badge">AI-Powered Grievance Portal</span>
            <h1>Smart Hostel Complaint System</h1>
            <p>B.Tech AI & Data Science Project</p>
        </div>

        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">
                <strong>Error:</strong> <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <% if ("logged_out".equalsIgnoreCase(request.getParameter("message"))) { %>
            <div class="alert alert-success">
                You have been safely logged out.
            </div>
        <% } %>

        <form action="<%= request.getContextPath() %>/login" method="POST">
            <!-- Role Toggle -->
            <div class="role-selector">
                <div class="role-option">
                    <input type="radio" id="role-student" name="loginRole" value="STUDENT" checked>
                    <label for="role-student">Student Portal</label>
                </div>
                <div class="role-option">
                    <input type="radio" id="role-admin" name="loginRole" value="ADMIN">
                    <label for="role-admin">Hostel Admin</label>
                </div>
            </div>

            <!-- Email -->
            <div class="form-group">
                <label class="form-label" for="email">Institutional Email</label>
                <input type="email" id="email" name="email" class="form-control"
                       placeholder="e.g. tharun@student.edu"
                       value="<%= request.getAttribute("enteredEmail") != null ? request.getAttribute("enteredEmail") : "" %>"
                       required autocomplete="email">
            </div>

            <!-- Password -->
            <div class="form-group">
                <label class="form-label" for="password">Password</label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="••••••••" required autocomplete="current-password">
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px; font-size: 15px;">
                Sign In to Dashboard
            </button>
        </form>

        <div style="text-align: center; margin-top: 16px; font-size: 13px; color: #64748b;">
            Don't have an account? 
            <a href="<%= request.getContextPath() %>/register" style="font-weight: 600; color: #2563eb;">
                Sign Up as Student &rarr;
            </a>
        </div>

        <!-- College Evaluation Demo Quick-Fillers -->
        <div class="demo-helpers">
            <p>Quick Evaluation Demo Accounts (Pre-seeded):</p>
            <div class="demo-btns">
                <button type="button" id="btn-fill-student" class="btn btn-secondary btn-sm">
                    Fill Student Demo
                </button>
                <button type="button" id="btn-fill-admin" class="btn btn-secondary btn-sm">
                    Fill Admin Demo
                </button>
            </div>
        </div>
    </div>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
