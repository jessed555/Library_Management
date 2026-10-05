package org.example.library_management.Exception;

public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(Long id) {
        super("No loan found with id:"+id);
    }
}
