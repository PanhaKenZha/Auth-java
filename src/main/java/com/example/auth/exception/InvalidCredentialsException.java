package com.example.auth.exception;

/**
 * Thrown when the email or password is wrong. The message does not say which one,
 * so nobody can use the login form to find out which emails have accounts.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Email or password is incorrect.");
    }
}
