package com.hostel.complaint.service;

import com.hostel.complaint.model.User;
import com.hostel.complaint.util.ValidationException;

/**
 * Service interface for user authentication.
 */
public interface IAuthService {

    User authenticate(String email, String password) throws ValidationException;
}
