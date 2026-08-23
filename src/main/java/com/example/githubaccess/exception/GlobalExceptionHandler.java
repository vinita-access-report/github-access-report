package com.example.githubaccess.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrganizationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(
            OrganizationNotFoundException ex) {
        return response(
                HttpStatus.NOT_FOUND,
                ex.getMessage());
    }

    @ExceptionHandler(RateLimitException.class)
    public ResponseEntity<Map<String, Object>> rateLimit(
            RateLimitException ex) {
        return response(
                HttpStatus.TOO_MANY_REQUESTS,
                ex.getMessage());
    }

    @ExceptionHandler(GitHubApiException.class)
    public ResponseEntity<Map<String, Object>> github(
            GitHubApiException ex) {
        return response(
                HttpStatus.BAD_GATEWAY,
                ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> validation(
            ConstraintViolationException ex) {
        return response(
                HttpStatus.BAD_REQUEST,
                "Invalid request: " + ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> unexpected(
            Exception ex) {

        ex.printStackTrace();

        String message = ex.getMessage();

        if (message == null || message.trim().isEmpty()) {
            message = ex.getClass().getName();
        }

        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                message);
    }
    
    private ResponseEntity<Map<String, Object>> response(
            HttpStatus status,
            String message) {

        Map<String, Object> body =
                new LinkedHashMap<String, Object>();

        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);

        return ResponseEntity
                .status(status)
                .body(body);
    }
}
