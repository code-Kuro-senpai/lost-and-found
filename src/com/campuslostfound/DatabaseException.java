package com.campuslostfound;

// Custom checked exception for database errors.
// Extends Exception (not RuntimeException) making it a checked exception —
// callers MUST handle it with try/catch or declare throws. This is Week 6 material.
public class DatabaseException extends Exception {
    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
