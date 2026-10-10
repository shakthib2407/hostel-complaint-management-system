package com.hostel.complaint.dao;

import com.hostel.complaint.model.Student;
import com.hostel.complaint.model.User;
import java.util.List;

/**
 * Data Access Object interface for User entities.
 * Demonstrates OOP Abstraction and Repository design pattern.
 */
public interface IUserDAO {

    User findById(int id);

    User findByEmail(String email);

    boolean save(User user);

    boolean update(User user);

    List<Student> getAllStudents();
}
