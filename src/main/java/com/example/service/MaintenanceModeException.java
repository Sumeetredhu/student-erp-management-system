package com.example.service;

/**
 * A custom exception thrown when a student or instructor tries
 * to make a change while maintenance mode is active.
 */
public class MaintenanceModeException extends Exception {

    public MaintenanceModeException(String message) {
        super(message);
    }
}