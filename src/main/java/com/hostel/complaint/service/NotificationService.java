package com.hostel.complaint.service;

import com.hostel.complaint.dao.INotificationDAO;
import com.hostel.complaint.dao.NotificationDAO;
import com.hostel.complaint.model.Notification;

import java.util.List;

/**
 * Service class for managing in-app student notifications.
 */
public class NotificationService {

    private final INotificationDAO notificationDAO;

    public NotificationService() {
        this(new NotificationDAO());
    }

    public NotificationService(INotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    public List<Notification> getNotificationsForUser(int userId) {
        return notificationDAO.findByUserId(userId);
    }

    public boolean markAsRead(int notificationId, int userId) {
        return notificationDAO.markAsRead(notificationId, userId);
    }

    public boolean markAllAsRead(int userId) {
        return notificationDAO.markAllAsRead(userId);
    }

    public int getUnreadCount(int userId) {
        return notificationDAO.getUnreadCount(userId);
    }
}
