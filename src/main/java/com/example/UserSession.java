// Save as: com/example/UserSession.java
// (Place this in the root 'com.example' package)
package com.example;

/**
 * A singleton class to hold the logged-in user's session data.
 * This class is shared across the entire application.
 */
public class UserSession {
    private static UserSession instance;
    private String loggedInUsername; // This is the user_id
    private String role;

    private UserSession() {} // Private constructor for singleton

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setLoggedInUser(String username, String role) {
        this.loggedInUsername = username;
        this.role = role;
    }

    public String getLoggedInUsername() {
        return loggedInUsername;
    }

    public String getRole() {
        return role;
    }

    public void clearSession() {
        this.loggedInUsername = null;
        this.role = null;
    }
}