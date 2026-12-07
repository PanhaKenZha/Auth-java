package com.example.auth.audit;

import com.example.auth.audit.AuditEvent.Action;
import com.example.auth.authorization.Role;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AuditRepository {
    private static final int PAGE_SIZE = 50;

    private final JdbcTemplate jdbc;

    public AuditRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<AuditEvent> findBefore(long before) {
        return jdbc.query("""
                SELECT id, action, actor_email, subject_email, previous_role, new_role, occurred_at
                FROM audit_events
                WHERE id < ?
                ORDER BY id DESC
                LIMIT ?
                """, (row, index) -> readEvent(row), before, PAGE_SIZE);
    }

    public void insert(Action action, String actor, String subject, Role previous, Role next) {
        jdbc.update("""
                INSERT INTO audit_events (action, actor_email, subject_email, previous_role, new_role)
                VALUES (?, ?, ?, ?, ?)
                """, action.name(), actor, subject, roleName(previous), roleName(next));
    }

    private static AuditEvent readEvent(ResultSet row) throws SQLException {
        return new AuditEvent(
                row.getLong("id"),
                Action.valueOf(row.getString("action")),
                row.getString("actor_email"),
                row.getString("subject_email"),
                readRole(row.getString("previous_role")),
                readRole(row.getString("new_role")),
                row.getTimestamp("occurred_at").toInstant());
    }

    private static Role readRole(String name) {
        return name == null ? null : Role.valueOf(name);
    }

    private static String roleName(Role role) {
        return role == null ? null : role.name();
    }
}
