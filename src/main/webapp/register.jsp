<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Registration | Smart Hostel Complaint System</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
    <style>
        body {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            background: radial-gradient(circle at 10% 20%, #1e3a8a 0%, #0f172a 90%);
            padding: 30px 20px;
        }
        .register-wrapper {
            width: 100%;
            max-width: 580px;
        }
        .register-card {
            background: #ffffff;
            border-radius: 18px;
            box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.35);
            padding: 36px 32px;
            border: 1px solid rgba(255, 255, 255, 0.1);
        }
        .register-header {
            text-align: center;
            margin-bottom: 24px;
        }
        .register-badge {
            display: inline-block;
            background: #eff6ff;
            color: #1d4ed8;
            font-size: 11px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 1px;
            padding: 5px 12px;
            border-radius: 9999px;
            margin-bottom: 10px;
            border: 1px solid #bfdbfe;
        }
        .register-header h1 {
            font-size: 22px;
            font-weight: 800;
            color: #0f172a;
            margin-bottom: 4px;
        }
        .register-header p {
            font-size: 13px;
            color: #64748b;
        }
        .grid-2 {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px;
        }
        @media (max-width: 600px) {
            .grid-2 { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body>

<div class="register-wrapper">
    <div class="register-card">
        <div class="register-header">
            <span class="register-badge">Student Portal</span>
            <h1>Create Student Account</h1>
            <p>Register as a hostel resident to submit and track complaints</p>
        </div>

        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">
                <strong>Registration Error:</strong> <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <form action="<%= request.getContextPath() %>/register" method="POST">
            <!-- Full Name & Roll Number -->
            <div class="grid-2">
                <div class="form-group">
                    <label class="form-label" for="name">Full Name *</label>
                    <input type="text" id="name" name="name" class="form-control"
                           placeholder="e.g. Rahul Sharma" required
                           value="<%= request.getAttribute("enteredName") != null ? request.getAttribute("enteredName") : "" %>">
                </div>

                <div class="form-group">
                    <label class="form-label" for="studentId">Student / Roll ID *</label>
                    <input type="text" id="studentId" name="studentId" class="form-control"
                           placeholder="e.g. STU202605" required
                           value="<%= request.getAttribute("enteredStudentId") != null ? request.getAttribute("enteredStudentId") : "" %>">
                </div>
            </div>

            <!-- Email & Phone -->
            <div class="grid-2">
                <div class="form-group">
                    <label class="form-label" for="email">Institutional Email *</label>
                    <input type="email" id="email" name="email" class="form-control"
                           placeholder="e.g. rahul@student.edu" required
                           value="<%= request.getAttribute("enteredEmail") != null ? request.getAttribute("enteredEmail") : "" %>">
                </div>

                <div class="form-group">
                    <label class="form-label" for="phoneNumber">Mobile Number *</label>
                    <input type="tel" id="phoneNumber" name="phoneNumber" class="form-control"
                           placeholder="e.g. +91 98765 43210" required
                           value="<%= request.getAttribute("enteredPhone") != null ? request.getAttribute("enteredPhone") : "" %>">
                </div>
            </div>

            <!-- Block & Room -->
            <div class="grid-2">
                <div class="form-group">
                    <label class="form-label" for="hostelBlock">Hostel Block *</label>
                    <select id="hostelBlock" name="hostelBlock" class="form-select" required>
                        <option value="Block A" selected>Block A (Senior Wing)</option>
                        <option value="Block B">Block B (Junior Wing)</option>
                        <option value="Block C">Block C (PG Block)</option>
                        <option value="Kaveri Hostel">Kaveri Hostel</option>
                        <option value="Ganga Hostel">Ganga Hostel</option>
                    </select>
                </div>

                <div class="form-group">
                    <label class="form-label" for="roomNumber">Room Number *</label>
                    <input type="text" id="roomNumber" name="roomNumber" class="form-control"
                           placeholder="e.g. 302" required
                           value="<%= request.getAttribute("enteredRoom") != null ? request.getAttribute("enteredRoom") : "" %>">
                </div>
            </div>

            <!-- Password & Confirm Password -->
            <div class="grid-2">
                <div class="form-group">
                    <label class="form-label" for="password">Password *</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Min 6 characters" required minlength="6">
                </div>

                <div class="form-group">
                    <label class="form-label" for="confirmPassword">Confirm Password *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           placeholder="Re-enter password" required minlength="6">
                </div>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px; font-size: 15px; margin-top: 10px;">
                Complete Registration &amp; Sign In
            </button>
        </form>

        <div style="text-align: center; margin-top: 20px; font-size: 13px; color: #64748b;">
            Already have an account? 
            <a href="<%= request.getContextPath() %>/login" style="font-weight: 600; color: #2563eb;">
                Sign In to Dashboard &rarr;
            </a>
        </div>
    </div>
</div>

</body>
</html>
