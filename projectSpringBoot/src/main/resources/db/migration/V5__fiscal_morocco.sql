-- =============================================================================
-- V5 — Module fiscal Maroc (facturation légale)
-- Profil émetteur (ICE/IF/RC), séquence de factures, colonnes fiscales sur bills.
-- Montants en MAD entiers (dirhams) — documentés ; pas de centimes pour compat FE.
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Clinic fiscal identity (single-row config, id=1 seeded)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS clinic_fiscal_profile (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    legal_name          VARCHAR(255) NOT NULL,
    trade_name          VARCHAR(255) NULL,
    ice                 VARCHAR(15)  NOT NULL COMMENT 'Identifiant Commun de l''Entreprise (15 car.)',
    if_tax_id           VARCHAR(20)  NULL COMMENT 'Identifiant Fiscal',
    rc                  VARCHAR(40)  NULL COMMENT 'Registre de Commerce',
    patente             VARCHAR(40)  NULL,
    cnss                VARCHAR(40)  NULL,
    address_line        VARCHAR(500) NOT NULL,
    city                VARCHAR(100) NOT NULL DEFAULT 'Casablanca',
    postal_code         VARCHAR(20)  NULL,
    country             VARCHAR(80)  NOT NULL DEFAULT 'Maroc',
    phone               VARCHAR(30)  NULL,
    email               VARCHAR(255) NULL,
    website             VARCHAR(255) NULL,
    capital_mad         INT          NULL COMMENT 'Capital social en MAD',
    default_tva_rate    INT          NOT NULL DEFAULT 20 COMMENT 'TVA % (0,7,10,14,20)',
    invoice_prefix      VARCHAR(20)  NOT NULL DEFAULT 'FAC',
    legal_footer        VARCHAR(1000) NULL COMMENT 'Mentions légales bas de page',
    bank_rib            VARCHAR(64)  NULL,
    bank_name           VARCHAR(120) NULL,
    currency            VARCHAR(3)   NOT NULL DEFAULT 'MAD',
    active              BIT(1)       NOT NULL DEFAULT b'1',
    created_at          DATETIME(6)  NOT NULL,
    updated_at          DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fiscal_ice (ice)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Continuous invoice numbering per year (atomic next value)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS invoice_sequences (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    series_year     INT         NOT NULL,
    prefix          VARCHAR(20) NOT NULL DEFAULT 'FAC',
    current_value   BIGINT      NOT NULL DEFAULT 0,
    updated_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_invoice_seq_year_prefix (series_year, prefix)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Extend bills with fiscal fields (idempotent ADD COLUMN)
-- ---------------------------------------------------------------------------
SET @db := DATABASE();

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'invoice_number');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN invoice_number VARCHAR(40) NULL AFTER id',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'invoice_type');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN invoice_type VARCHAR(20) NULL DEFAULT ''INVOICE'' AFTER invoice_number',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'related_invoice_id');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN related_invoice_id BIGINT NULL AFTER invoice_type',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'amount_ht');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN amount_ht INT NOT NULL DEFAULT 0 AFTER currency',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'tva_rate');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN tva_rate INT NOT NULL DEFAULT 20 AFTER amount_ht',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'amount_tva');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN amount_tva INT NOT NULL DEFAULT 0 AFTER tva_rate',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'amount_ttc');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN amount_ttc INT NOT NULL DEFAULT 0 AFTER amount_tva',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'client_ice');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN client_ice VARCHAR(15) NULL AFTER amount_ttc',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'client_if');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN client_if VARCHAR(20) NULL AFTER client_ice',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'seller_snapshot');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN seller_snapshot VARCHAR(1500) NULL AFTER client_if',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND COLUMN_NAME = 'fiscal_finalized');
SET @sql := IF(@exist = 0,
    'ALTER TABLE bills ADD COLUMN fiscal_finalized BIT(1) NOT NULL DEFAULT 0 AFTER seller_snapshot',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND INDEX_NAME = 'uk_bills_invoice_number');
SET @sql := IF(@exist = 0,
    'CREATE UNIQUE INDEX uk_bills_invoice_number ON bills (invoice_number)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'bills' AND INDEX_NAME = 'idx_bills_invoice_type');
SET @sql := IF(@exist = 0,
    'CREATE INDEX idx_bills_invoice_type ON bills (invoice_type)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Seed default fiscal profile for Clinique Atlas Santé (demo — replace ICE in real deploy)
INSERT INTO clinic_fiscal_profile (
    id, legal_name, trade_name, ice, if_tax_id, rc, patente, address_line, city, postal_code,
    country, phone, email, website, capital_mad, default_tva_rate, invoice_prefix, legal_footer,
    bank_rib, bank_name, currency, active, created_at, updated_at
)
SELECT 1,
       'Clinique Atlas Santé SARL',
       'Clinique Atlas Santé',
       '001234567000012',
       '12345678',
       'RC Casablanca 123456',
       'Patente 987654',
       'Boulevard Zerktouni, Casablanca 20000',
       'Casablanca',
       '20000',
       'Maroc',
       '+212 522 000 000',
       'contact@clinique-atlas.ma',
       'www.clinique-atlas.ma',
       100000,
       20,
       'FAC',
       'ICE 001234567000012 · IF 12345678 · RC Casablanca 123456 · TVA selon réglementation en vigueur. Facture émise conformément à la législation marocaine.',
       NULL,
       'Attijariwafa Bank',
       'MAD',
       b'1',
       UTC_TIMESTAMP(6),
       UTC_TIMESTAMP(6)
WHERE NOT EXISTS (SELECT 1 FROM clinic_fiscal_profile WHERE id = 1);

INSERT INTO invoice_sequences (series_year, prefix, current_value, updated_at)
SELECT YEAR(CURDATE()), 'FAC', 0, UTC_TIMESTAMP(6)
WHERE NOT EXISTS (
    SELECT 1 FROM invoice_sequences WHERE series_year = YEAR(CURDATE()) AND prefix = 'FAC'
);
