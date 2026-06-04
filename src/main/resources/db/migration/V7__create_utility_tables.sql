CREATE TABLE email_log (
    id         BIGSERIAL    PRIMARY KEY,
    to_user_id BIGINT       REFERENCES "user"(id),
    to_email   VARCHAR(100) NOT NULL,
    subject    VARCHAR(255) NOT NULL,
    body       TEXT         NOT NULL,
    event_type VARCHAR(50)  NOT NULL,
    status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    sent_at    TIMESTAMP,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE INDEX idx_email_log_status     ON email_log(status);
CREATE INDEX idx_email_log_event_type ON email_log(event_type);

CREATE TABLE audit_log (
    id          BIGSERIAL    PRIMARY KEY,
    entity_name VARCHAR(100) NOT NULL,
    entity_id   BIGINT       NOT NULL,
    action      VARCHAR(20)  NOT NULL,
    changed_by  BIGINT       REFERENCES "user"(id),
    old_values  JSONB,
    new_values  JSONB,
    changed_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_log_entity ON audit_log(entity_name, entity_id);
CREATE INDEX idx_audit_log_time   ON audit_log(changed_at);
