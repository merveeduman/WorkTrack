
package com.merve.worktrack.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.authentication.BadCredentialsException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleNotFound(
            ResourceNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }
@ExceptionHandler(BadCredentialsException.class)
public ResponseEntity<String> handleBadCredentials(
        BadCredentialsException exception) {

    return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body("E-posta veya şifre hatalı.");
}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(
            Exception exception) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Beklenmeyen bir hata oluştu.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String, String>> handleValidationException(
        MethodArgumentNotValidException exception) {

    Map<String, String> errors = new HashMap<>();

    for (FieldError error : exception.getBindingResult().getFieldErrors()) {
        errors.put(error.getField(), error.getDefaultMessage());
    }

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(errors);
}

@ExceptionHandler(
    org.springframework.security.access.AccessDeniedException.class
)
public ResponseEntity<String> handleAccessDenied(
        org.springframework.security.access.AccessDeniedException ex) {

    return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ex.getMessage());
}

}
