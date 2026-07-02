package com.example.domain;

public class NotificationGetSet {
    private int id;
    private String userId;
    private String message;
    private String createdAt;

    public NotificationGetSet(int id, String userId, String message, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getUserId() { return userId; }
    public String getMessage() { return message; }
    public String getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "[" + createdAt + "] " + message;
    }
}