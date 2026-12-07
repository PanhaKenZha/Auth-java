package com.example.auth.controller;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * The email and password fields sent by the sign-in and sign-up form.
 * Spring fills this record from the request and checks the annotations when it is marked {@code @Valid}.
 */
public record CredentialsForm(

        @Size(max = 254)
        @Pattern(regexp = CredentialsForm.EMAIL_PATTERN)
        String email,

        @Size(min = 8, max = 128)
        String password) {

    static final String EMAIL_PATTERN = "[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9-]+(?:\\.[a-z0-9-]+)+";

    /** Cleans the input before validation: trims the email, lowercases it, and turns missing fields into "". */
    public CredentialsForm {
        email = normalizeEmail(email);
        password = password == null ? "" : password;
    }

    static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }
}
