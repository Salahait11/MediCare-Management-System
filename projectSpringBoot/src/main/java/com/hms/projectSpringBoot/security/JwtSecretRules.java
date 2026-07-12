package com.hms.projectSpringBoot.security;

import java.util.List;
import java.util.Locale;

/**
 * Rules for JWT signing secrets — blocks known-weak / placeholder values.
 */
public final class JwtSecretRules {

    /** Historical default shipped in the repo (must never be used in production). */
    public static final String LEGACY_DEFAULT_SECRET =
            "HmsPfeMarocDevSecretKeyChangeMeInProduction2026!!";

    /**
     * Local-only fallback when {@code security.jwt.allow-insecure-defaults=true}
     * and JWT_SECRET is empty. Never use in production.
     */
    public static final String DEV_FALLBACK_SECRET =
            "HMS-LOCAL-DEV-ONLY-NOT-FOR-PRODUCTION-32b-min!!";

    private static final List<String> BANNED_EXACT = List.of(
            LEGACY_DEFAULT_SECRET,
            DEV_FALLBACK_SECRET,
            "secret",
            "password",
            "changeme",
            "change-me",
            "jwt_secret",
            "your-256-bit-secret"
    );

    private static final List<String> BANNED_CONTAINS = List.of(
            "changeme",
            "change_me",
            "change-me",
            "change me",
            "replace_me",
            "replace-me",
            "your_secret",
            "your-secret",
            "example",
            "todo",
            "xxx"
    );

    private JwtSecretRules() {
    }

    public static boolean isBlank(String secret) {
        return secret == null || secret.isBlank();
    }

    public static boolean isBanned(String secret) {
        if (isBlank(secret)) {
            return true;
        }
        String s = secret.trim();
        String lower = s.toLowerCase(Locale.ROOT);
        for (String b : BANNED_EXACT) {
            if (b.equalsIgnoreCase(s)) {
                return true;
            }
        }
        for (String b : BANNED_CONTAINS) {
            if (lower.contains(b)) {
                return true;
            }
        }
        if (s.startsWith("CHANGE_ME") || s.startsWith("CHANGE-ME")) {
            return true;
        }
        return false;
    }

    /** Minimum entropy proxy: at least 32 characters for raw secrets. */
    public static boolean isLongEnough(String secret) {
        return secret != null && secret.trim().length() >= 32;
    }

    /**
     * Resolve the effective secret or throw.
     *
     * @param configured       value from env / properties (may be blank)
     * @param allowInsecure    if true, may fall back to DEV_FALLBACK_SECRET with warnings
     * @return non-blank secret to sign JWT
     */
    public static String resolveOrFail(String configured, boolean allowInsecure) {
        String secret = configured == null ? "" : configured.trim();

        if (isBlank(secret)) {
            if (allowInsecure) {
                return DEV_FALLBACK_SECRET;
            }
            throw new IllegalStateException(
                    "JWT_SECRET / security.jwt.secret is required. "
                            + "Generate with: openssl rand -base64 48 "
                            + "(set security.jwt.allow-insecure-defaults=true only for local dev).");
        }

        if (!isLongEnough(secret)) {
            if (allowInsecure) {
                return secret; // still weak but warned by caller
            }
            throw new IllegalStateException(
                    "JWT secret too short (min 32 characters). Use: openssl rand -base64 48");
        }

        if (isBanned(secret)) {
            if (allowInsecure) {
                return secret; // caller must log critical warning
            }
            throw new IllegalStateException(
                    "JWT secret is a known insecure/default value. "
                            + "Generate a unique secret: openssl rand -base64 48");
        }

        return secret;
    }
}
