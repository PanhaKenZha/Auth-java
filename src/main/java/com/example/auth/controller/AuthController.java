package com.example.auth.controller;

import com.example.auth.audit.AuditEvent.Action;
import com.example.auth.audit.AuditService;
import com.example.auth.controller.ApiResponses.Account;
import com.example.auth.controller.ApiResponses.Message;
import com.example.auth.exception.NotSignedInException;
import com.example.auth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * The account API used by app.js.
 * Errors are thrown as exceptions and turned into JSON by {@link ApiExceptionHandler}.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    static final String SESSION_EMAIL = "email";

    private final UserService userService;
    private final AuditService audit;

    public AuthController(UserService userService, AuditService audit) {
        this.userService = userService;
        this.audit = audit;
    }

    @PostMapping(path = "/register", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Account register(@Valid @ModelAttribute CredentialsForm form, HttpServletRequest request) {
        userService.register(form.email(), form.password());
        return signIn(request, form.email());
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Account login(@Valid @ModelAttribute CredentialsForm form, HttpServletRequest request) {
        userService.authenticate(form.email(), form.password());
        return signIn(request, form.email());
    }

    @GetMapping("/me")
    public Account me(@SessionAttribute(name = SESSION_EMAIL, required = false) String email) {
        if (email == null) {
            throw new NotSignedInException();
        }
        return new Account(email);
    }

    @PostMapping("/logout")
    public Message logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            String email = (String) session.getAttribute(SESSION_EMAIL);
            session.invalidate();
            if (email != null) {
                audit.record(Action.LOGGED_OUT, email, email);
            }
        }
        return new Message("Signed out.");
    }

    /**
     * Starts a fresh session for the user. Any old session is thrown away first,
     * so a session id that existed before login cannot be reused (session fixation).
     */
    private static Account signIn(HttpServletRequest request, String email) {
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(SESSION_EMAIL, email);
        return new Account(email);
    }
}
