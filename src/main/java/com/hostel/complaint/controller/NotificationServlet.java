package com.hostel.complaint.controller;

import com.hostel.complaint.model.Notification;
import com.hostel.complaint.model.User;
import com.hostel.complaint.service.NotificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Controller managing in-app notifications for students and administrators.
 */
@WebServlet(name = "NotificationServlet", urlPatterns = {"/student/notifications", "/notifications/mark-read", "/notifications/mark-all-read"})
public class NotificationServlet extends HttpServlet {

    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<Notification> notifications = notificationService.getNotificationsForUser(user.getId());
        int unreadCount = notificationService.getUnreadCount(user.getId());

        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);
        request.setAttribute("user", user);

        request.getRequestDispatcher("/student/notifications.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();
        if ("/notifications/mark-all-read".equalsIgnoreCase(path)) {
            notificationService.markAllAsRead(user.getId());
        } else {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.trim().isEmpty()) {
                try {
                    int notifId = Integer.parseInt(idParam.trim());
                    notificationService.markAsRead(notifId, user.getId());
                } catch (NumberFormatException ignored) {}
            }
        }

        // Redirect back to referring page or notifications
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            response.sendRedirect(referer);
        } else {
            response.sendRedirect(request.getContextPath() + "/student/notifications");
        }
    }
}
