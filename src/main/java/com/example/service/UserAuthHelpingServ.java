package com.example.service;

import com.example.PasswordHelpingService; // Import our bcrypt util
import com.example.data.UserAuthDBCon;
import com.example.domain.UserAuthGetSet;
import java.sql.SQLException;
import java.util.List;

/**
 * The "brain" for user auth management. Handles password hashing.
 */
public class UserAuthHelpingServ {

    private UserAuthDBCon userAuthDao;

    public UserAuthHelpingServ() {
        this.userAuthDao = new UserAuthDBCon();
    }

    public List<UserAuthGetSet> getAllUsers() throws SQLException {
        return userAuthDao.getAllUsers();
    }



    /**
     * Adds a new user. Hashes the plain text password before saving.
     */
    public void addUser(String userId, String username, String role, String plainPassword, String status) throws Exception {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }


        String passwordToStore = PasswordHelpingService.hashPassword(  plainPassword);

        UserAuthGetSet user = new UserAuthGetSet(userId, username, role, passwordToStore, status, null);
        userAuthDao.addUser(user);
    }

    /**
     * Updates a user's details. Does not change the password.
     */
    public boolean updateUser(String userId, String username, String role, String status, String lastLogin) throws Exception {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }

        // Create a UserAuth object without the hash
        UserAuthGetSet user = new UserAuthGetSet(userId, username, role, null, status, lastLogin);
        return userAuthDao.updateUser(user);
    }

    /**
     * Deletes a user.
     */
    public boolean deleteUser(String userId) throws SQLException {

        return userAuthDao.deleteUser(userId);
    }




    /**
     * Changes a user's password.
     * Verifies the old password first, then hashes and saves the new one.
     */
    public void changePassword(String userId, String oldPassword, String newPassword) throws Exception {

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password cannot be empty.");
        }

        String storedHash = userAuthDao.getPasswordHash(userId);
        if (storedHash == null) {
            throw new Exception("User not found.");
        }

        if (!PasswordHelpingService.checkPassword(oldPassword, storedHash)) {
            throw new Exception("Old password is incorrect.");
        }

        String newHash = PasswordHelpingService.hashPassword(newPassword);

        userAuthDao.updatePassword(userId, newHash);
    }
}