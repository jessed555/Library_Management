package org.example.library_management.Exception;

public class InvalidCurrentPasswordException extends RuntimeException {
    public InvalidCurrentPasswordException() {
        super("Current password is missing or incorrect");
    }
}
