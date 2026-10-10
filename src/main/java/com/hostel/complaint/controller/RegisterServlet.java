package com.hostel.complaint.controller;

import com.hostel.complaint.dao.IUserDAO;
import com.hostel.complaint.dao.UserDAO;
import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
import com.hostel.complaint.util.PasswordUtil;
import com.hostel.complaint.util.ValidationException;
import com.hostel.complaint.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controller handling new Student Account Registration.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private final IUserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String studentId = request.getParameter("studentId");
        String email = request.getParameter("email");
        String phoneNumber = request.getParameter("phoneNumber");
        String hostelBlock = request.getParameter("hostelBlock");
        String roomNumber = request.getParameter("roomNumber");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            ValidationUtil.validateLength(name, "Full Name", 2, 80);
            ValidationUtil.validateLength(studentId, "Student Roll ID", 3, 30);
            ValidationUtil.validateEmail(email);
            ValidationUtil.validateLength(password, "Password", 6, 50);

            if (!password.equals(confirmPassword)) {
                throw new ValidationException("Passwords do not match.");
            }

            // Check if email already registered
            User existing = userDAO.findByEmail(email.trim());
            if (existing != null) {
                throw new ValidationException("An account with this institutional email already exists.");
            }

            // Create new Student entity
            Student student = new Student();
            student.setName(ValidationUtil.sanitize(name));
            student.setStudentId(ValidationUtil.sanitize(studentId));
            student.setEmail(email.trim().toLowerCase());
            student.setPasswordHash(PasswordUtil.hashPassword(password));
            student.setPhoneNumber(ValidationUtil.sanitize(phoneNumber));
            student.setHostelBlock(ValidationUtil.sanitize(hostelBlock));
            student.setRoomNumber(ValidationUtil.sanitize(roomNumber));
            student.setRole("STUDENT");

            boolean saved = userDAO.save(student);
            if (!saved) {
                throw new ValidationException("Could not complete registration. Please try again.");
            }

            // Auto-login new student
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", student);
            session.setAttribute("userRole", "STUDENT");
            session.setAttribute("userName", student.getName());

            response.sendRedirect(request.getContextPath() + "/student/dashboard");

        } catch (ValidationException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("enteredName", name);
            request.setAttribute("enteredStudentId", studentId);
            request.setAttribute("enteredEmail", email);
            request.setAttribute("enteredPhone", phoneNumber);
            request.setAttribute("enteredRoom", roomNumber);
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
}
