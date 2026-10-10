package com.hostel.complaint.controller;

import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintCategory;
import com.hostel.complaint.model.ComplaintPriority;
import com.hostel.complaint.model.ComplaintStatus;
import com.hostel.complaint.model.ComplaintStatusHistory;
import com.hostel.complaint.model.User;
import com.hostel.complaint.service.ComplaintService;
import com.hostel.complaint.service.IComplaintService;
import com.hostel.complaint.util.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Controller handling individual complaint inspection, category correction,
 * priority escalation, department assignment, remarks, and resolution recording.
 */
@WebServlet(name = "AdminComplaintDetailsServlet", urlPatterns = {"/admin/complaint-details"})
public class AdminComplaintDetailsServlet extends HttpServlet {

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

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/manage-complaints");
            return;
        }

        try {
            int complaintId = Integer.parseInt(idParam.trim());
            Complaint complaint = complaintService.getComplaintDetails(complaintId, user);

            if (complaint == null) {
                response.sendRedirect(request.getContextPath() + "/admin/manage-complaints?error=not_found");
                return;
            }

            List<ComplaintStatusHistory> history = complaintService.getStatusHistory(complaintId);

            request.setAttribute("complaint", complaint);
            request.setAttribute("history", history);
            request.setAttribute("categories", ComplaintCategory.getAll());
            request.setAttribute("statuses", ComplaintStatus.values());
            request.setAttribute("priorities", ComplaintPriority.values());
            request.setAttribute("isUpdated", "true".equalsIgnoreCase(request.getParameter("updated")));

            request.getRequestDispatcher("/admin/complaint-details.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/manage-complaints?error=invalid_id");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (!(user instanceof Administrator)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Administrator admin = (Administrator) user;
        String idParam = request.getParameter("complaintId");
        String statusParam = request.getParameter("status");
        String priorityParam = request.getParameter("priority");
        String categoryParam = request.getParameter("finalCategory");
        String department = request.getParameter("assignedDepartment");
        String staff = request.getParameter("assignedStaff");
        String remarks = request.getParameter("remarks");
        String resolutionDetails = request.getParameter("resolutionDetails");

        try {
            int complaintId = Integer.parseInt(idParam.trim());
            ComplaintStatus newStatus = ComplaintStatus.fromString(statusParam);
            ComplaintPriority newPriority = ComplaintPriority.fromString(priorityParam);

            complaintService.updateComplaintStatus(
                    complaintId, newStatus, newPriority, categoryParam,
                    department, staff, remarks, resolutionDetails, admin
            );

            response.sendRedirect(request.getContextPath() + "/admin/complaint-details?id=" + complaintId + "&updated=true");

        } catch (ValidationException e) {
            response.sendRedirect(request.getContextPath() + "/admin/complaint-details?id=" + idParam + "&error=" + e.getMessage());
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/complaint-details?id=" + idParam + "&error=system_error");
        }
    }
}
