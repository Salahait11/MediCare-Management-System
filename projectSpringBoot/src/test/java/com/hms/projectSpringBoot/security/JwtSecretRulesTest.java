package com.hms.projectSpringBoot.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtSecretRulesTest {

    @Test
    void bansLegacyDefault() {
        assertTrue(JwtSecretRules.isBanned(JwtSecretRules.LEGACY_DEFAULT_SECRET));
    }

    @Test
    void bansChangeMePlaceholders() {
        assertTrue(JwtSecretRules.isBanned("CHANGE_ME_run_openssl"));
        assertTrue(JwtSecretRules.isBanned("my-changeme-secret-value-long-enough!!"));
    }

    @Test
    void acceptsStrongSecret() {
        String strong = "xK9$mP2vL8nQ4wR7tY1uI0oP3aS6dF9gH2jK5lZ8xC1vB4nM7";
        assertFalse(JwtSecretRules.isBanned(strong));
        assertTrue(JwtSecretRules.isLongEnough(strong));
    }

    @Test
    void prodModeRejectsEmpty() {
        assertThrows(IllegalStateException.class,
                () -> JwtSecretRules.resolveOrFail("", false));
    }

    @Test
    void prodModeRejectsLegacyDefault() {
        assertThrows(IllegalStateException.class,
                () -> JwtSecretRules.resolveOrFail(JwtSecretRules.LEGACY_DEFAULT_SECRET, false));
    }

    @Test
    void prodModeRejectsShort() {
        assertThrows(IllegalStateException.class,
                () -> JwtSecretRules.resolveOrFail("tooshort", false));
    }

    @Test
    void devModeAllowsEmptyWithFallback() {
        String resolved = JwtSecretRules.resolveOrFail("", true);
        assertEquals(JwtSecretRules.DEV_FALLBACK_SECRET, resolved);
    }

    @Test
    void prodModeAcceptsStrong() {
        String strong = "xK9$mP2vL8nQ4wR7tY1uI0oP3aS6dF9gH2jK5lZ8xC1vB4nM7";
        assertEquals(strong, JwtSecretRules.resolveOrFail(strong, false));
    }
}
