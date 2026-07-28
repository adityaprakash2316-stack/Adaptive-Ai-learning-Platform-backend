package com.smart.tutor.frontend.exception;

import com.smart.tutor.frontend.common.ErrorResponse;
import com.smart.tutor.frontend.common.ValidationResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

/**
 * Global validation/error handling for the frontend integration layer only ({@code
 * basePackages = "com.smart.tutor.frontend.controller"}). Scoped deliberately -- the rest of the
 * application has its own, already-completed error handling per controller, and this advice must
 * not change what any existing endpoint returns on failure.
 */
@RestControllerAdvice(basePackages = "com.smart.tutor.frontend.controller")
public class FrontendGlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationResponse> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(ValidationResponse.of(fieldErrors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ValidationResponse> handleConstraintViolation(ConstraintViolationException e) {
        Map<String, String> fieldErrors = new HashMap<>();
        e.getConstraintViolations().forEach(violation ->
                fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));
        return ResponseEntity.badRequest().body(ValidationResponse.of(fieldErrors));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException e) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        status = status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status;
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.name(), e.getReason()));
    }
}
