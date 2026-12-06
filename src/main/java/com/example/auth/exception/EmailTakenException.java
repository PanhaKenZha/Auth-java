package com.example.auth.exception;

/** Thrown when someone registers with an email that already has an account. */
public class EmailTakenException extends RuntimeException {

    public EmailTakenException() {
        super("An account already exists for this email.");
    }
}
