package com.hostel.complaint.controller;

import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.User;
import com.hostel.complaint.service.ComplaintService;
import com.hostel.complaint.service.IComplaintService;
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
 * Controller rendering the Administrator Dashboard.
 * Serves real aggregated MySQL statistics, charts data, and recent complaint activity.
 */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    private final IComplaintService complaintService = new ComplaintService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (!(user instanceof Administrator)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Administrator admin = (Administrator) user;

        // Fetch dynamic metrics from MySQL
        Map<String, Integer> stats = complaintService.getAdminStats();
        Map<String, Integer> categoryDist = complaintService.getCategoryDistribution();
        Map<String, Integer> statusDist = complaintService.getStatusDistribution();
        Map<String, Integer> monthlyTrend = complaintService.getMonthlyTrend();

        // Recent complaints (latest 10)
        List<Complaint> recentComplaints = complaintService.getAdminComplaints(null, null, null, null, "newest");
        if (recentComplaints.size() > 10) {
            recentComplaints = recentComplaints.subList(0, 10);
        }

        request.setAttribute("admin", admin);
        request.setAttribute("stats", stats);
        request.setAttribute("categoryDist", categoryDist);
        request.setAttribute("statusDist", statusDist);
        request.setAttribute("monthlyTrend", monthlyTrend);
        request.setAttribute("recentComplaints", recentComplaints);

        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}
