package com.hostel.complaint.controller;

import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
import com.hostel.complaint.service.ComplaintService;
import com.hostel.complaint.service.IComplaintService;
import com.hostel.complaint.service.NotificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller rendering the Student Dashboard.
 * Dynamically queries actual MySQL statistics and complaint history for the logged-in student.
 */
@WebServlet(name = "StudentDashboardServlet", urlPatterns = {"/student/dashboard"})
public class StudentDashboardServlet extends HttpServlet {

    private final IComplaintService complaintService = new ComplaintService();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (!(user instanceof Student)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Student student = (Student) user;

        // Fetch real database records for this student
        List<Complaint> studentComplaints = complaintService.getStudentComplaints(student.getId());
        Map<String, Integer> stats = complaintService.getStudentStats(student.getId());
        int unreadNotifs = notificationService.getUnreadCount(student.getId());

        request.setAttribute("student", student);
        request.setAttribute("complaints", studentComplaints);
        request.setAttribute("stats", stats);
        request.setAttribute("unreadNotifs", unreadNotifs);

        request.getRequestDispatcher("/student/dashboard.jsp").forward(request, response);
    }
}
