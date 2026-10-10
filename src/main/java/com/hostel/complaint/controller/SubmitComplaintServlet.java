package com.hostel.complaint.controller;

import com.hostel.complaint.model.Complaint;
import com.hostel.complaint.model.ComplaintCategory;
import com.hostel.complaint.model.Student;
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

/**
 * Controller handling complaint registration by students.
 * Integrates Naive Bayes text classification and atomic MySQL persistence.
 */
@WebServlet(name = "SubmitComplaintServlet", urlPatterns = {"/student/submit-complaint"})
public class SubmitComplaintServlet extends HttpServlet {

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

        request.setAttribute("student", user);
        request.setAttribute("categories", ComplaintCategory.getAll());
        request.getRequestDispatcher("/student/submit-complaint.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (!(user instanceof Student)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Student student = (Student) user;

        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String category = request.getParameter("category");
        String hostelBlock = request.getParameter("hostelBlock");
        String roomNumber = request.getParameter("roomNumber");
        String attachment = request.getParameter("attachment"); // optional

        try {
            Complaint createdComplaint = complaintService.submitComplaint(
                    student, title, description, category, hostelBlock, roomNumber, attachment
            );

            // Redirect to tracking page with confirmation message
            response.sendRedirect(request.getContextPath() + "/student/complaint-details?id=" +
                    createdComplaint.getId() + "&created=true");

        } catch (ValidationException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("enteredTitle", title);
            request.setAttribute("enteredDescription", description);
            request.setAttribute("enteredCategory", category);
            request.setAttribute("categories", ComplaintCategory.getAll());
            request.setAttribute("student", student);
            request.getRequestDispatcher("/student/submit-complaint.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Error saving complaint: " + e.getMessage());
            request.setAttribute("categories", ComplaintCategory.getAll());
            request.setAttribute("student", student);
            request.getRequestDispatcher("/student/submit-complaint.jsp").forward(request, response);
        }
    }
}
