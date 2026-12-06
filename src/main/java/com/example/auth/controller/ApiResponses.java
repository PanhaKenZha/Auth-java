package com.example.auth.controller;

/** JSON bodies the API sends. Spring turns each record into JSON, e.g. {"email":"a@b.com"}. */
public final class ApiResponses {

    private ApiResponses() {
    }

    public record Account(String email) {
    }

    public record Message(String message) {
    }
}
