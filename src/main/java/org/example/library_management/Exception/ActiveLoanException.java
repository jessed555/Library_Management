package org.example.library_management.Exception;

public class ActiveLoanException extends RuntimeException {
    public ActiveLoanException(String message) {
        super(message);
    }
}
