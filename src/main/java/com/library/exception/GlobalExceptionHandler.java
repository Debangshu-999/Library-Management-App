package com.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 - Resource not found
    @ExceptionHandler({BookNotFoundException.class, MemberNotFoundException.class, LoanNotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(LibraryException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(errorBody(404, e.getMessage()));
    }

    // 400 - Business rule violations
    @ExceptionHandler({MaxLoansExceededException.class, DuplicateLoanException.class,
            BookUnavailableException.class, InvalidLoanOperationException.class,
            OutstandingPenaltyException.class})
    public ResponseEntity<Map<String, Object>> handleBusinessRule(LibraryException e) {
        return ResponseEntity.badRequest()
                .body(errorBody(400, e.getMessage()));
    }

    // 204 - Member has no active loans
    @ExceptionHandler(NoActiveLoansException.class)
    public ResponseEntity<Map<String, Object>> handleNoActiveLoans(NoActiveLoansException e) {
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(errorBody(204, e.getMessage()));
    }

    // 413 - File too large
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(errorBody(413, "File size exceeds the 5MB limit"));
    }

    // 500 - CRUD operation failures
    @ExceptionHandler({BookCreationException.class, BookUpdateException.class, BookDeletionException.class,
            MemberCreationException.class, MemberUpdateException.class, MemberDeletionException.class,
            LoanCreationException.class})
    public ResponseEntity<Map<String, Object>> handleOperationFailure(LibraryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorBody(500, e.getMessage()));
    }

    // 401 - Invalid or expired token
    @ExceptionHandler({InvalidTokenException.class, TokenExpiredException.class})
    public ResponseEntity<Map<String, Object>> handleTokenExceptions(LibraryException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorBody(401, e.getMessage()));
    }

    // 401 - Wrong email or password
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorBody(401, e.getMessage()));
    }

    // 409 - Email already registered
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleUserAlreadyExists(UserAlreadyExistsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(errorBody(409, e.getMessage()));
    }

    // 500 - Unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorBody(500, "An unexpected error occurred: " + e.getMessage()));
    }

    private Map<String, Object> errorBody(int status, String message) {
        return Map.of(
                "status", status,
                "message", message,
                "timestamp", LocalDateTime.now().toString()
        );
    }
}
