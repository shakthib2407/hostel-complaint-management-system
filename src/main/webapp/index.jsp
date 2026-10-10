<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Redirect to login or active session dashboard
    if (session.getAttribute("currentUser") != null) {
        com.hostel.complaint.model.User user = (com.hostel.complaint.model.User) session.getAttribute("currentUser");
        if (user.canManageComplaints()) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/student/dashboard");
        }
    } else {
        response.sendRedirect(request.getContextPath() + "/login");
    }
%>
