package org.example.library_management.Exception;

public class BookNotAvailableException extends RuntimeException
{
    public BookNotAvailableException(Long id ) {
        super("Book with id:"+id+" is not available");
    }
}
