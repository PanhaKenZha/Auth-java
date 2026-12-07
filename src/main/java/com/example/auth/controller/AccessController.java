package com.example.auth.controller;

import com.example.auth.audit.AuditEvent;
import com.example.auth.audit.AuditService;
import com.example.auth.authorization.AuthorizationService;
import com.example.auth.authorization.Permission;
import com.example.auth.authorization.Role;
import com.example.auth.authorization.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.example.auth.controller.AuthController.SESSION_EMAIL;

@RestController
@RequestMapping("/api")
public class AccessController {
    private static final String FIRST_AUDIT_PAGE = "9223372036854775807";

    private final AuthorizationService authorization;
    private final RoleService roles;
    private final AuditService audit;

    public AccessController(AuthorizationService authorization, RoleService roles, AuditService audit) {
        this.authorization = authorization;
        this.roles = roles;
        this.audit = audit;
    }

    public record Access(Role role, List<Permission> permissions) {}

    @GetMapping("/access")
    public Access access(@SessionAttribute(name = SESSION_EMAIL, required = false) String email) {
        Role role = authorization.roleOf(email);
        return new Access(role, role.permissions());
    }

    @GetMapping("/audit")
    public List<AuditEvent> audit(@SessionAttribute(name = SESSION_EMAIL, required = false) String viewer,
                                  @RequestParam(defaultValue = FIRST_AUDIT_PAGE) long before) {
        if (before < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a positive audit cursor.");
        }
        return audit.recent(viewer, before);
    }

    @PostMapping(path = "/admin/roles", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeRole(@SessionAttribute(name = SESSION_EMAIL, required = false) String actor,
                           @RequestParam String email, @RequestParam Role role) {
        String normalized = CredentialsForm.normalizeEmail(email);
        if (normalized.length() > 254 || !normalized.matches(CredentialsForm.EMAIL_PATTERN)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email.");
        }
        roles.changeRole(actor, normalized, role);
    }
}
