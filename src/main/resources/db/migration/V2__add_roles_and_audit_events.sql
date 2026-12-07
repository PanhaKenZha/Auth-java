ALTER TABLE users
    ADD COLUMN role VARCHAR(16) NOT NULL DEFAULT 'USER',
    ADD CONSTRAINT chk_users_role CHECK (role IN ('USER', 'AUDITOR', 'ADMIN'));

CREATE TABLE audit_events (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(32) NOT NULL,
    actor_email VARCHAR(254) CHARACTER SET ascii COLLATE ascii_bin,
    subject_email VARCHAR(254) CHARACTER SET ascii COLLATE ascii_bin,
    previous_role VARCHAR(16),
    new_role VARCHAR(16),
    occurred_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE = InnoDB;
