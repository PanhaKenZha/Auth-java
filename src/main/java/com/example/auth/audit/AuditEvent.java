package com.example.auth.audit;

import com.example.auth.authorization.Role;

import java.time.Instant;

public record AuditEvent(long id, Action action, String actorEmail, String subjectEmail,
                         Role previousRole, Role newRole, Instant occurredAt) {
    public enum Action {
        REGISTERED,
        LOGIN_SUCCEEDED,
        LOGIN_FAILED,
        LOGGED_OUT,
        ROLE_CHANGED
    }
}
 