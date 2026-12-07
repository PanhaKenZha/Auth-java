package com.example.auth.audit;

import com.example.auth.audit.AuditEvent.Action;
import com.example.auth.authorization.AuthorizationService;
import com.example.auth.authorization.Permission;
import com.example.auth.authorization.Role;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {
    private final AuditRepository events;
    private final AuthorizationService authorization;

    public AuditService(AuditRepository events, AuthorizationService authorization) {
        this.events = events;
        this.authorization = authorization;
    }

    public void record(Action action, String actor, String subject) {
        events.insert(action, actor, subject, null, null);
    }

    public void roleChanged(String actor, String subject, Role previous, Role next) {
        events.insert(Action.ROLE_CHANGED, actor, subject, previous, next);
    }

    public List<AuditEvent> recent(String viewer, long before) {
        authorization.require(viewer, Permission.READ_AUDIT);
        return events.findBefore(before);
    }
}
