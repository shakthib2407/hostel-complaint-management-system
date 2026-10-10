package com.hostel.complaint.controller;

import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintCategory;
import com.hostel.complaint.model.ComplaintPriority;
import com.hostel.complaint.model.ComplaintStatus;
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

/**
 * Controller handling the Administrator Complaint Management table, search, and multi-parameter filters.
 */
@WebServlet(name = "AdminComplaintManagementServlet", urlPatterns = {"/admin/manage-complaints"})
public class AdminComplaintManagementServlet extends HttpServlet {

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

        String search = request.getParameter("search");
        String category = request.getParameter("category");
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");

        List<Complaint> complaints = complaintService.getAdminComplaints(search, category, status, priority, "newest");

        request.setAttribute("complaints", complaints);
        request.setAttribute("search", search);
        request.setAttribute("selectedCategory", category);
        request.setAttribute("selectedStatus", status);
        request.setAttribute("selectedPriority", priority);

        request.setAttribute("categories", ComplaintCategory.getAll());
        request.setAttribute("statuses", ComplaintStatus.values());
        request.setAttribute("priorities", ComplaintPriority.values());

        request.getRequestDispatcher("/admin/manage-complaints.jsp").forward(request, response);
    }
}
