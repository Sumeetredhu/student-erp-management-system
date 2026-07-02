package com.example.service;

import com.example.data.NotificationDBCon;
import com.example.domain.NotificationGetSet;
import java.sql.SQLException;
import java.util.List;

public class NotificationHelpingServ {
    private NotificationDBCon notificationDao;

    public NotificationHelpingServ() {
        this.notificationDao = new NotificationDBCon();
    }

    public void sendNotification(String targetUserId, String message) throws Exception {
        if (targetUserId == null || targetUserId.trim().isEmpty()) {
            throw new Exception("Target User ID cannot be empty.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new Exception("Message cannot be empty.");
        }
        notificationDao.addNotification(targetUserId, message);
    }

    public List<NotificationGetSet> getMyNotifications(String userId) throws SQLException {
        return notificationDao.getNotificationsForUser(userId);
    }
}