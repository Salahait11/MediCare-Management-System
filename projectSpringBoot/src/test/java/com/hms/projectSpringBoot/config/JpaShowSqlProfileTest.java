package com.hms.projectSpringBoot.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ensures SQL logging is not on by default and is dev-profile only (audit P1).
 */
class JpaShowSqlProfileTest {

    @Test
    void defaultApplicationPropertiesHaveShowSqlOff() throws Exception {
        Properties p = load("projectSpringBoot/src/main/resources/application.properties");
        String v = p.getProperty("spring.jpa.show-sql", "");
        // Default after env placeholder: false
        assertTrue(v.contains("false") || v.equals("false"),
                "default show-sql must be false, got: " + v);
        assertFalse(v.matches(".*:true\\s*$") || v.equals("true"),
                "must not default to true");
    }

    @Test
    void prodProfileForcesShowSqlOff() throws Exception {
        Properties p = load("projectSpringBoot/src/main/resources/application-prod.properties");
        assertEquals("false", p.getProperty("spring.jpa.show-sql"));
    }

    @Test
    void devProfileEnablesShowSql() throws Exception {
        Path path = resolve("projectSpringBoot/src/main/resources/application-dev.properties");
        assertTrue(Files.isRegularFile(path), "application-dev.properties required");
        Properties p = new Properties();
        try (var in = Files.newInputStream(path)) {
            p.load(in);
        }
        assertEquals("true", p.getProperty("spring.jpa.show-sql"));
        assertTrue(Boolean.parseBoolean(p.getProperty("spring.jpa.properties.hibernate.format_sql", "false"))
                || "true".equals(p.getProperty("spring.jpa.properties.hibernate.format_sql")));
    }

    private static Properties load(String relative) throws Exception {
        Path path = resolve(relative);
        assertTrue(Files.isRegularFile(path), "missing " + relative);
        Properties p = new Properties();
        try (var in = Files.newInputStream(path)) {
            p.load(in);
        }
        return p;
    }

    private static Path resolve(String relative) {
        Path cwd = Path.of("").toAbsolutePath();
        Path[] candidates = {
                cwd.resolve("../" + relative),
                cwd.resolve(relative),
                cwd.getParent() != null ? cwd.getParent().resolve(relative) : null
        };
        for (Path p : candidates) {
            if (p != null && Files.isRegularFile(p)) {
                return p;
            }
        }
        Path dir = cwd;
        for (int i = 0; i < 5 && dir != null; i++) {
            Path p = dir.resolve(relative);
            if (Files.isRegularFile(p)) {
                return p;
            }
            dir = dir.getParent();
        }
        return cwd.resolve(relative);
    }
}
