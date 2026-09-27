package org.example.library_management.Exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("email already exists:"+email);
    }
}
