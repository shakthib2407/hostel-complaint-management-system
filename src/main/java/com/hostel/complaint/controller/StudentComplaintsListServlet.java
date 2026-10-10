package com.hostel.complaint.controller;

import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.Student;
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
 * Controller displaying full list of complaints submitted by the student.
 */
@WebServlet(name = "StudentComplaintsListServlet", urlPatterns = {"/student/my-complaints"})
public class StudentComplaintsListServlet extends HttpServlet {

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

        Student student = (Student) user;
        List<Complaint> complaints = complaintService.getStudentComplaints(student.getId());

        request.setAttribute("student", student);
        request.setAttribute("complaints", complaints);
        request.getRequestDispatcher("/student/my-complaints.jsp").forward(request, response);
    }
}
