package org.example.library_management.Exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(Long id) {

        super("Book with id "+ id +" not found");
    }
}
