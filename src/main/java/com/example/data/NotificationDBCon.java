package com.example.data;

import com.example.domain.NotificationGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDBCon {

    public void addNotification(String userId, String message) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, message) VALUES (?, ?)";
        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.setString(2, message);
            stmt.executeUpdate();
        }
    }

    public List<NotificationGetSet> getNotificationsForUser(String userId) throws SQLException {
        List<NotificationGetSet> list = new ArrayList<>();
        String sql = "SELECT id, user_id, message, created_at FROM notifications WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DbHelpingService.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new NotificationGetSet(
                        rs.getInt("id"),
                        rs.getString("user_id"),
                        rs.getString("message"),
                        rs.getString("created_at")
                ));
            }
        }
        return list;
    }
}