package org.example.library_management.Exception;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<String> handleBookNotFound(BookNotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());

    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> handleValidation(MethodArgumentNotValidException ex){
        Map<String,String> errors =  new HashMap<>();
        for (FieldError fieldError: ex.getBindingResult().getFieldErrors()){
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errors);
    }
    @ExceptionHandler(DuplicateISBNException.class)
    public ResponseEntity<String> handleDuplicateISBNException(DuplicateISBNException ex){
        return ResponseEntity.status(409)
                .body(ex.getMessage());
    }
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<String> handleDuplicateEmailException(DuplicateEmailException ex){
        return ResponseEntity.status(409)
                .body(ex.getMessage());
    }
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException(UserNotFoundException ex){
        return ResponseEntity.status(404)
                .body(ex.getMessage());
    }
    @ExceptionHandler(LoanNotFoundException.class)
    public ResponseEntity<String> handleLoanNotFoundException(LoanNotFoundException ex){
        return ResponseEntity.status(404)
                .body(ex.getMessage());
    }
    @ExceptionHandler(LoanAlreadyReturnedException.class)
    public ResponseEntity<String> handleLoanAlreadyReturnedException(LoanAlreadyReturnedException ex){
        return ResponseEntity.status(409)
                .body(ex.getMessage());
    }
    @ExceptionHandler(BookNotAvailableException.class)
    public ResponseEntity<String> handleBookNotAvailableException(BookNotAvailableException ex){
        return ResponseEntity.status(409)
                .body(ex.getMessage());
    }
    @ExceptionHandler(ActiveLoanException.class)
    public ResponseEntity<String> handleActiveLoanException(ActiveLoanException ex){
        return ResponseEntity.status(409)
                .body(ex.getMessage());
    }
    @ExceptionHandler(HasLoansException.class)
    public ResponseEntity<String> handleHasLoansException(HasLoansException ex){
        return ResponseEntity.status(409)
                .body(ex.getMessage());
    }
    @ExceptionHandler(InvalidCurrentPasswordException.class)
    public ResponseEntity<String> handleInvalidCurrentPasswordException(InvalidCurrentPasswordException ex){
        return ResponseEntity.status(400)
                .body(ex.getMessage());
    }
    // Two requests changed the same row at the same time and this one lost (see @Version on Book and User)
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<String> handleOptimisticLock(OptimisticLockingFailureException ex){
        return ResponseEntity.status(409)
                .body("This was changed by another request at the same time, please try again");
    }
    // The database refused the change (unique or foreign key). The real message is not sent because it exposes table details
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrityViolation(DataIntegrityViolationException ex){
        return ResponseEntity.status(409)
                .body("The request conflicts with existing data");
    }
    // ?sort= was given a field that does not exist
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<String> handleUnknownSortField(PropertyReferenceException ex){
        return ResponseEntity.status(400)
                .body("Cannot sort by unknown field: " + ex.getPropertyName());
    }
}
