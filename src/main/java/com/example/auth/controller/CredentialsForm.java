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
        @Pattern(regexp = "[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9-]+(?:\\.[a-z0-9-]+)+")
        String email,

        @Size(min = 8, max = 128)
        String password) {

    /** Cleans the input before validation: trims the email, lowercases it, and turns missing fields into "". */
    public CredentialsForm {
        email = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        password = password == null ? "" : password;
    }
}
