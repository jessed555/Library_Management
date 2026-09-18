package org.example.library_management.Exception;

public class DuplicateISBNException extends RuntimeException {
    public DuplicateISBNException(String isbn) {
        super("Isbn already exists:"+isbn);
    }
}
