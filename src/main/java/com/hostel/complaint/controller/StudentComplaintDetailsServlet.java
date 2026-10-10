package com.hostel.complaint.controller;

import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintStatusHistory;
import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
import com.hostel.complaint.service.ComplaintService;
import com.hostel.complaint.service.IComplaintService;
import com.hostel.complaint.util.UnauthorizedAccessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Controller displaying detailed tracking information, ML predictions, and status timeline
 * for a specific complaint submitted by the student.
 */
@WebServlet(name = "StudentComplaintDetailsServlet", urlPatterns = {"/student/complaint-details"})
public class StudentComplaintDetailsServlet extends HttpServlet {

    private final IComplaintService complaintService = new ComplaintService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (!(user instanceof Student)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idParam = request.getParameter("id");
        String codeParam = request.getParameter("code");

        if ((idParam == null || idParam.trim().isEmpty()) && (codeParam == null || codeParam.trim().isEmpty())) {
            response.sendRedirect(request.getContextPath() + "/student/dashboard");
            return;
        }

        try {
            Complaint complaint = null;
            if (idParam != null && !idParam.trim().isEmpty()) {
                int complaintId = Integer.parseInt(idParam.trim());
                complaint = complaintService.getComplaintDetails(complaintId, user);
            } else if (codeParam != null && !codeParam.trim().isEmpty()) {
                complaint = complaintService.getComplaintByCode(codeParam.trim(), user);
            }

            if (complaint == null) {
                response.sendRedirect(request.getContextPath() + "/student/dashboard?error=not_found");
                return;
            }

            List<ComplaintStatusHistory> history = complaintService.getStatusHistory(complaint.getId());

            request.setAttribute("complaint", complaint);
            request.setAttribute("history", history);
            request.setAttribute("isCreated", "true".equalsIgnoreCase(request.getParameter("created")));

            request.getRequestDispatcher("/student/complaint-details.jsp").forward(request, response);

        } catch (UnauthorizedAccessException e) {
            response.sendRedirect(request.getContextPath() + "/student/dashboard?error=access_denied");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/student/dashboard?error=invalid_id");
        }
    }
}
