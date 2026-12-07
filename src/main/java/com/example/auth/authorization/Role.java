package com.example.auth.authorization;

import java.util.List;

public enum Role {
    USER,
    AUDITOR(Permission.READ_AUDIT),
    ADMIN(Permission.READ_AUDIT, Permission.MANAGE_ROLES);

    private final List<Permission> permissions;

    Role(Permission... permissions) {
        this.permissions = List.of(permissions);
    }

    public boolean allows(Permission permission) {
        return permissions.contains(permission);
    }

    public List<Permission> permissions() {
        return permissions;
    }
}
