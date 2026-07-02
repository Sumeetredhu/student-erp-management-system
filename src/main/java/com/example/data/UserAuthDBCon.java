package com.example.data;

import com.example.domain.UserAuthGetSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages all database operations for the 'users_auth' table in the AUTH database.
 */
public class UserAuthDBCon {

    /**
     * Fetches all users from the auth database.
     */
    public List<UserAuthGetSet> getAllUsers() throws SQLException {
        List<UserAuthGetSet> users = new ArrayList<>();
        String sql = "SELECT user_id, username, role, status, last_login FROM users_auth";

        try (Connection conn = DbHelpingService.getAuthConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                UserAuthGetSet user = new UserAuthGetSet(
                        rs.getString("user_id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        null, // Don't expose hash
                        rs.getString("status"),
                        rs.getString("last_login")
                );
                users.add(user);
            }
        }
        return users;
    }

    /**
     * Adds a new user to the auth database.
     */
    public void addUser(UserAuthGetSet user) throws SQLException {
        String sql = "INSERT INTO users_auth(user_id, username, role, password_hash, status) VALUES(?, ?, ?, ?, ?)";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUserId());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getRole());
            stmt.setString(4, user.getPasswordHash()); // The hashed password
            stmt.setString(5, user.getStatus());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates an existing user's details ,not the password.
     */
    public boolean updateUser(UserAuthGetSet user) throws SQLException {
        String sql = "UPDATE users_auth SET username=?, role=?, status=?, last_login=? WHERE user_id=?";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getRole());
            stmt.setString(3, user.getStatus());
            stmt.setString(4, user.getLastLogin());
            stmt.setString(5, user.getUserId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }

    /**
     * Deletes a user from the auth database by their ID.
     */
    public boolean deleteUser(String userId) throws SQLException {
        String sql = "DELETE FROM users_auth WHERE user_id=?";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        }
    }

    /**
     * Fetches the stored password hash for a specific user.
     * Used to verify the "Old Password" before changing it.
     */
    public String getPasswordHash(String userId) throws SQLException {
        String sql = "SELECT password_hash FROM users_auth WHERE user_id = ?";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("password_hash");
            }
        }
        return null; // User not found
    }

    /**
     * Updates the last_login timestamp for a user to the current server time.
     */
    public void updateLastLogin(String userId) {
        String sql = "UPDATE users_auth SET last_login = NOW() WHERE user_id = ?";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Updates only the password for a user.
     */
    public boolean updatePassword(String userId, String newHash) throws SQLException {
        String sql = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newHash);
            stmt.setString(2, userId);

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        }
    }
}