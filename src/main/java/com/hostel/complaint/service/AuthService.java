package com.hostel.complaint.service;

import com.hostel.complaint.dao.IUserDAO;
import com.hostel.complaint.dao.UserDAO;
import com.hostel.complaint.model.User;
import com.hostel.complaint.util.PasswordUtil;
import com.hostel.complaint.util.ValidationException;

/**
 * Concrete implementation of IAuthService.
 * Enforces secure credentials check and returns authenticated polymorphic User instance.
 */
public class AuthService implements IAuthService {

    private final IUserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(IUserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User authenticate(String email, String password) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email address is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password is required.");
        }

        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            // Intentionally vague error message for security
            throw new ValidationException("Invalid email address or password.");
        }

        boolean matched = PasswordUtil.verifyPassword(password, user.getPasswordHash());
        if (!matched) {
            throw new ValidationException("Invalid email address or password.");
        }

        return user;
    }
}
