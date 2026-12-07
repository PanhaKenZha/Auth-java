package com.example.auth.authorization;

import com.example.auth.audit.AuditService;
import com.example.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoleService {
    private final UserRepository users;
    private final AuthorizationService authorization;
    private final AuditService audit;

    public RoleService(UserRepository users, AuthorizationService authorization, AuditService audit) {
        this.users = users;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Transactional
    public void changeRole(String actor, String email, Role role) {
        authorization.require(actor, Permission.MANAGE_ROLES);
        if (role == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator roles are managed in MySQL.");
        }
        var user = users.findForRoleUpdate(email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found."));
        Role previous = user.getRole();
        if (previous == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator roles are managed in MySQL.");
        }
        if (previous != role) {
            user.setRole(role);
            audit.roleChanged(actor, email, previous, role);
        }
    }
}
