package org.example.library_management.Exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("User not found at id:"+ id);
    }
}
