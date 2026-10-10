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
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

/**
 * Controller providing administrative analytics, statistical breakdowns, and CSV export.
 */
@WebServlet(name = "ReportServlet", urlPatterns = {"/admin/reports", "/admin/export-csv"})
public class ReportServlet extends HttpServlet {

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

        String path = request.getServletPath();

        // Handle CSV Export
        if ("/admin/export-csv".equalsIgnoreCase(path)) {
            exportComplaintsCsv(response);
            return;
        }

        // Render Reports Page
        Map<String, Integer> stats = complaintService.getAdminStats();
        Map<String, Integer> categoryDist = complaintService.getCategoryDistribution();
        Map<String, Integer> statusDist = complaintService.getStatusDistribution();
        Map<String, Integer> monthlyTrend = complaintService.getMonthlyTrend();

        request.setAttribute("stats", stats);
        request.setAttribute("categoryDist", categoryDist);
        request.setAttribute("statusDist", statusDist);
        request.setAttribute("monthlyTrend", monthlyTrend);

        request.getRequestDispatcher("/admin/reports.jsp").forward(request, response);
    }

    private void exportComplaintsCsv(HttpServletResponse response) throws IOException {
        List<Complaint> complaints = complaintService.getAdminComplaints(null, null, null, null, "newest");

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"hostel_complaints_report.csv\"");

        PrintWriter writer = response.getWriter();
        // CSV Header
        writer.println("Complaint ID,Student Name,Roll Number,Room,Block,Title,Predicted Category,Final Category,Priority,Status,Assigned Department,Created At,Resolved At");

        for (Complaint c : complaints) {
            writer.println(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                    escapeCsv(c.getComplaintCode()),
                    escapeCsv(c.getStudentName()),
                    escapeCsv(c.getStudentRollNumber()),
                    escapeCsv(c.getRoomNumber()),
                    escapeCsv(c.getHostelBlock()),
                    escapeCsv(c.getTitle()),
                    escapeCsv(c.getPredictedCategory()),
                    escapeCsv(c.getFinalCategory()),
                    escapeCsv(c.getPriority().name()),
                    escapeCsv(c.getStatus().name()),
                    escapeCsv(c.getAssignedDepartment() != null ? c.getAssignedDepartment() : "Unassigned"),
                    escapeCsv(c.getFormattedCreatedAt()),
                    escapeCsv(c.getFormattedResolvedAt())
            ));
        }
        writer.flush();
    }

    private String escapeCsv(String str) {
        if (str == null) return "";
        return str.replace("\"", "\"\"");
    }
}
