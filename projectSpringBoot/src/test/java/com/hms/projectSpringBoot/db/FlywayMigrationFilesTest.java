package com.hms.projectSpringBoot.db;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ensures Flyway migration scripts are present and ordered (schema ownership).
 */
class FlywayMigrationFilesTest {

    @Test
    void migrationFolderContainsVersionedScripts() throws Exception {
        URL url = getClass().getClassLoader().getResource("db/migration");
        assertNotNull(url, "classpath:db/migration must exist");

        Path dir = Path.of(url.toURI());
        assertTrue(Files.isDirectory(dir));

        List<String> names;
        try (Stream<Path> stream = Files.list(dir)) {
            names = stream
                    .map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".sql"))
                    .sorted()
                    .toList();
        }

        assertFalse(names.isEmpty(), "at least one migration SQL expected");
        assertTrue(names.stream().anyMatch(n -> n.startsWith("V1__")),
                "V1 baseline required: " + names);
        assertTrue(names.stream().anyMatch(n -> n.startsWith("V2__")),
                "V2 legacy align required: " + names);
        assertTrue(names.stream().anyMatch(n -> n.startsWith("V3__")),
                "V3 refresh_tokens required: " + names);
        assertTrue(names.stream().anyMatch(n -> n.startsWith("V4__")),
                "V4 indexes FK/filters required: " + names);
        assertTrue(names.stream().anyMatch(n -> n.startsWith("V5__")),
                "V5 fiscal Morocco required: " + names);

        // Flyway naming: V{version}__{description}.sql
        for (String n : names) {
            assertTrue(n.matches("V\\d+__.+\\.sql"),
                    "invalid Flyway name: " + n);
        }
    }

    @Test
    void v4IndexesSqlDefinesFilterAndCompositeIndexes() throws Exception {
        URL url = getClass().getClassLoader().getResource("db/migration/V4__indexes_fk_filters.sql");
        assertNotNull(url, "V4__indexes_fk_filters.sql required");
        String sql = Files.readString(Path.of(url.toURI())).toLowerCase();

        for (String idx : List.of(
                "idx_appointments_email",
                "idx_appointments_doctor_date",
                "idx_appointments_user_date",
                "idx_bills_status",
                "idx_bills_invoice_date",
                "idx_bills_patient_invoice",
                "idx_medicines_stock",
                "idx_medicines_name",
                "idx_prescriptions_date",
                "idx_prescriptions_doctor_date",
                "idx_users_role_department",
                "idx_refresh_tokens_user_revoked",
                "idx_departments_name")) {
            assertTrue(sql.contains(idx), "V4 must define " + idx);
        }
        // Idempotent pattern for re-runs / legacy DBs
        assertTrue(sql.contains("information_schema.statistics"),
                "V4 should create indexes only if missing");
    }

    @Test
    void v5FiscalSqlDefinesIceAndInvoiceSequence() throws Exception {
        URL url = getClass().getClassLoader().getResource("db/migration/V5__fiscal_morocco.sql");
        assertNotNull(url, "V5__fiscal_morocco.sql required");
        String sql = Files.readString(Path.of(url.toURI())).toLowerCase();
        assertTrue(sql.contains("clinic_fiscal_profile"), "fiscal profile table");
        assertTrue(sql.contains("invoice_sequences"), "invoice sequence table");
        assertTrue(sql.contains("invoice_number"), "bill invoice_number column");
        assertTrue(sql.contains("amount_ht") && sql.contains("amount_tva") && sql.contains("amount_ttc"));
        assertTrue(sql.contains("ice"), "ICE field");
    }

    @Test
    void baselineSqlCreatesCoreTables() throws IOException, URISyntaxException {
        URL url = getClass().getClassLoader().getResource("db/migration/V1__baseline_hms_schema.sql");
        assertNotNull(url);
        String sql = Files.readString(Path.of(url.toURI())).toLowerCase();

        for (String table : List.of(
                "departments", "users", "audit_logs", "appointments",
                "bills", "medicines", "prescriptions", "reports", "tests")) {
            assertTrue(sql.contains("create table if not exists " + table),
                    "V1 must create table " + table);
        }
        assertTrue(sql.contains("currency"), "bills.currency (MAD) expected in baseline");
        assertTrue(sql.contains("amo_number"), "users.amo_number expected in baseline");
    }
}
