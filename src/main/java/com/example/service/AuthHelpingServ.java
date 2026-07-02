package com.example.service;

import com.example.UserSession;
import com.example.PasswordHelpingService;
import com.example.data.DbHelpingService;
import com.example.data.UserAuthDBCon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthHelpingServ {

    public enum LoginResult {
        SUCCESS,
        INVALID_PASSWORD,
        USER_NOT_FOUND,
        ACCOUNT_INACTIVE,
        DB_ERROR
    }

    private String userRole;
    private String userId;

    public LoginResult authenticate(String userId, String plainPassword) {
        String sql = "SELECT role, password_hash, status FROM users_auth WHERE user_id = ?";

        try (Connection conn = DbHelpingService.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                String status = rs.getString("status");
                String role = rs.getString("role");

                //  Is account inactive?
                if (!"active".equalsIgnoreCase(status)) {
                    return LoginResult.ACCOUNT_INACTIVE;
                }

                // Verify Password
                if (PasswordHelpingService.checkPassword(plainPassword, storedHash)) {
                    // SUCCESS

                    //  Update last login time
                    new UserAuthDBCon().updateLastLogin(userId);

                    //  Set session
                    this.userRole = role;
                    this.userId = userId;
                    UserSession.getInstance().setLoggedInUser(userId, role);

                    return LoginResult.SUCCESS;
                } else {
                    // FAILED
                    return LoginResult.INVALID_PASSWORD;
                }
            } else {
                return LoginResult.USER_NOT_FOUND;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            return LoginResult.DB_ERROR;
        }
    }

    public String getRole() { return userRole; }
    public String getUserId() { return userId; }
}