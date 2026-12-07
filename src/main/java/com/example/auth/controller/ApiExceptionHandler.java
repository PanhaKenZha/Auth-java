package com.example.auth.controller;

import com.example.auth.controller.ApiResponses.Message;
import com.example.auth.exception.EmailTakenException;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.exception.NotSignedInException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Turns exceptions into the {"message": "..."} JSON that the frontend shows to the user.
 * Each method handles one kind of error and picks its HTTP status code.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** A @Valid form failed its @Size or @Pattern checks. */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Message invalidForm() {
        return new Message("Enter a valid email and a password of 8 to 128 characters.");
    }

    @ExceptionHandler(EmailTakenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Message emailTaken(EmailTakenException e) {
        return new Message(e.getMessage());
    }

    @ExceptionHandler({InvalidCredentialsException.class, NotSignedInException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Message unauthorized(RuntimeException e) {
        return new Message(e.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Message databaseUnavailable(DataAccessException e) {
        log.error("Account storage failed", e);
        return new Message("Account storage is unavailable. Please try again.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Message> requestRejected(ResponseStatusException e) {
        String reason = e.getReason() == null ? messageFor(e.getStatusCode()) : e.getReason();
        return ResponseEntity.status(e.getStatusCode()).body(new Message(reason));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Message> otherErrors(Exception e) {
        // Spring's own request errors (404, 405, 415, ...) carry their status code.
        if (e instanceof ErrorResponse error) {
            HttpStatusCode status = error.getStatusCode();
            return ResponseEntity.status(status).body(new Message(messageFor(status)));
        }
        log.error("Unexpected error", e);
        return ResponseEntity.internalServerError()
                .body(new Message("Something went wrong. Please try again."));
    }

    private static String messageFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> "Page not found.";
            case 405 -> "Method not allowed.";
            case 415 -> "Send URL-encoded form data.";
            default -> "Invalid request.";
        };
    }
}
