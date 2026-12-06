package com.example.auth.exception;

/** Thrown when a page needs a signed-in user but the request has no active session. */
public class NotSignedInException extends RuntimeException {

    public NotSignedInException() {
        super("Sign in to continue.");
    }
}
