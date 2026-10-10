package com.hostel.complaint.filter;

import com.hostel.complaint.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Security and Role-Based Access Control (RBAC) Filter.
 * 
 * Intercepts incoming web requests to enforce:
 * 1. Session-based authentication
 * 2. Role authorization (Student vs. Administrator separation)
 * 3. Prevention of browser caching for sensitive user sessions
 */
@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {"/*"})
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Prevent client-side browser caching of dynamic authenticated views
        httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResponse.setHeader("Pragma", "no-cache");
        httpResponse.setDateHeader("Expires", 0);

        String contextPath = httpRequest.getContextPath();
        String uri = httpRequest.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Whitelist public assets and authentication endpoints
        boolean isPublicResource = path.equals("/") ||
                path.equals("/index.jsp") ||
                path.equals("/login") ||
                path.equals("/login.jsp") ||
                path.equals("/register") ||
                path.equals("/register.jsp") ||
                path.equals("/logout") ||
                path.startsWith("/assets/") ||
                path.endsWith(".css") ||
                path.endsWith(".js") ||
                path.endsWith(".png") ||
                path.endsWith(".jpg") ||
                path.endsWith(".svg") ||
                path.endsWith(".ico");

        if (isPublicResource) {
            chain.doFilter(request, response);
            return;
        }

        // Check active HTTP session
        HttpSession session = httpRequest.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            // Unauthenticated user -> redirect to login
            httpResponse.sendRedirect(contextPath + "/login?error=session_expired");
            return;
        }

        // Role-Based Authorization
        boolean isAdminPath = path.startsWith("/admin/") || path.startsWith("/admin-");
        boolean isStudentPath = path.startsWith("/student/") || path.startsWith("/student-");

        if (isAdminPath && !currentUser.canManageComplaints()) {
            // Student attempting to access admin route
            httpResponse.sendRedirect(contextPath + "/student/dashboard?error=unauthorized_admin_access");
            return;
        }

        if (isStudentPath && !currentUser.canSubmitComplaints() && !currentUser.canManageComplaints()) {
            // Unauthorized role attempting student route
            httpResponse.sendRedirect(contextPath + "/login?error=unauthorized");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
