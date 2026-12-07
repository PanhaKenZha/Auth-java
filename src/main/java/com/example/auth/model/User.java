package com.example.auth.model;

import com.example.auth.authorization.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;

/**
 * One row of the {@code users} table, created by
 * {@code src/main/resources/db/migration/V1__create_users.sql}.
 */
@Entity
@Table(name = "users")
public class User implements Persistable<String> {

    @Id
    @Column(length = 254)
    private String email;

    @Column(name = "password_salt", nullable = false, length = 16)
    private byte[] passwordSalt;

    @Column(name = "password_hash", nullable = false, length = 32)
    private byte[] passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Role role = Role.USER;

    /** Filled in by MySQL ({@code DEFAULT CURRENT_TIMESTAMP}). */
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    /**
     * The email is the primary key, so Spring Data cannot tell a new user from an
     * existing one by looking at the id. This flag makes {@code save()} always INSERT
     * a new user, so it can never overwrite an existing account.
     */
    @Transient
    private boolean isNew = true;

    protected User() {
        // Required by JPA.
    }

    public User(String email, byte[] passwordSalt, byte[] passwordHash) {
        this.email = email;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }

    @Override
    public String getId() {
        return email;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    public String getEmail() {
        return email;
    }

    public byte[] getPasswordSalt() {
        return passwordSalt;
    }

    public byte[] getPasswordHash() {
        return passwordHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
