-- =============================================================================
-- V11 — Table entity_audit_logs pour l'audit métier détaillé (hospital)
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS entity_audit_logs (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    entity_type     VARCHAR(50)  NOT NULL,
    entity_id       BIGINT       NOT NULL,
    action          VARCHAR(50)  NOT NULL,
    user_id         BIGINT       NOT NULL,
    user_name       VARCHAR(100) NULL,
    user_role       VARCHAR(30)  NULL,
    old_values      JSON         NULL,
    new_values      JSON         NULL,
    description     VARCHAR(500) NULL,
    ip_address      VARCHAR(45)  NULL,
    user_agent      VARCHAR(500) NULL,
    created_at      DATETIME(6)  NOT NULL,
    tenant_id       VARCHAR(64)  NOT NULL DEFAULT 'main',
    PRIMARY KEY (id),
    KEY idx_entity_audit_tenant (tenant_id),
    KEY idx_entity_audit_entity (entity_type, entity_id),
    KEY idx_entity_audit_user (user_id),
    KEY idx_entity_audit_timestamp (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
