package com.ecommerce.product.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.NoSuchElementException;

/**
 * WHAT: Maps service exceptions to HTTP statuses with one error shape.
 * WHY: Clients always get {status, error, message, timestamp} instead of
 *      Spring's default HTML/stack-trace responses.
 * HOW: IllegalArgument -> 400, NoSuchElement -> 404, IllegalState -> 409.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Error body returned for every failed request. */
    public record ErrorResponse(int status, String error,
                                String message, Instant timestamp) { }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> badRequest(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> notFound(NoSuchElementException ex) {
        return build(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> conflict(IllegalStateException ex) {
        return build(HttpStatus.CONFLICT, ex);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, Exception ex) {
        return ResponseEntity.status(status).body(new ErrorResponse(
                status.value(), status.getReasonPhrase(),
                ex.getMessage(), Instant.now()));
    }
}
