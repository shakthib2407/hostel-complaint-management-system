package com.hostel.complaint.dao;

import com.hostel.complaint.model.Notification;
import java.sql.Connection;
import java.util.List;

/**
 * Data Access Object interface for in-app Notifications.
 */
public interface INotificationDAO {

    boolean create(Notification notification, Connection conn);

    List<Notification> findByUserId(int userId);

    boolean markAsRead(int notificationId, int userId);

    boolean markAllAsRead(int userId);

    int getUnreadCount(int userId);
}
