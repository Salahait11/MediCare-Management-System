package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.JwtSecretRules;
import com.hms.projectSpringBoot.security.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT access + refresh tokens signed with a stable secret from configuration.
 * Secret is never regenerated at runtime (required for multi-instance / restarts).
 * Weak/default secrets are rejected when {@code security.jwt.allow-insecure-defaults=false}.
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    public static final String CLAIM_TOKEN_TYPE = "token_type";
    public static final String CLAIM_ROLE = "role";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final SecretKey signingKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtService(
            @Value("${security.jwt.secret:}") String secret,
            @Value("${security.jwt.allow-insecure-defaults:false}") boolean allowInsecureDefaults,
            @Value("${security.jwt.access-token-expiration-ms:900000}") long accessTokenExpirationMs,
            @Value("${security.jwt.refresh-token-expiration-ms:604800000}") long refreshTokenExpirationMs) {
        String resolved = JwtSecretRules.resolveOrFail(secret, allowInsecureDefaults);
        if (JwtSecretRules.isBlank(secret) && allowInsecureDefaults) {
            log.warn("JWT_SECRET empty — using DEV-ONLY fallback. Set JWT_SECRET for any shared/prod environment.");
        } else if (JwtSecretRules.isBanned(resolved) && allowInsecureDefaults) {
            log.error("JWT_SECRET is a known insecure/default value. Rotate immediately for non-local use.");
        } else if (!JwtSecretRules.isLongEnough(resolved) && allowInsecureDefaults) {
            log.warn("JWT_SECRET is shorter than 32 characters — weak for production.");
        }
        this.signingKey = buildSigningKey(resolved);
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
        log.info("JwtService initialized (access={}ms, refresh={}ms, insecureDefaultsAllowed={})",
                accessTokenExpirationMs, refreshTokenExpirationMs, allowInsecureDefaults);
    }

    private static SecretKey buildSigningKey(String secret) {
        byte[] keyBytes;
        try {
            // Prefer Base64-encoded secrets; fall back to raw UTF-8 material hashed to 256 bits
            keyBytes = Decoders.BASE64.decode(secret);
        } catch (Exception ignored) {
            try {
                keyBytes = MessageDigest.getInstance("SHA-256")
                        .digest(secret.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                throw new IllegalStateException("Unable to derive JWT signing key", e);
            }
        }
        if (keyBytes.length < 32) {
            // Pad weak keys to HS256 minimum length
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, Math.min(keyBytes.length, 32));
            keyBytes = padded;
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /** Access token (short-lived) — used for API Authorization header. */
    public String generateAccessToken(User user) {
        return buildToken(user, TYPE_ACCESS, accessTokenExpirationMs);
    }

    /** Refresh token (long-lived) — used only with /api/auth/refresh. */
    public String generateRefreshToken(User user) {
        return buildToken(user, TYPE_REFRESH, refreshTokenExpirationMs);
    }

    /**
     * Backward-compatible alias used by older call sites.
     * Prefer {@link #generateAccessToken(User)}.
     */
    public String generateJwt(User userDetails) {
        return generateAccessToken(userDetails);
    }

    private String buildToken(User user, String tokenType, long expirationMs) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_TOKEN_TYPE, tokenType);
        if (user.getRole() != null) {
            claims.put(CLAIM_ROLE, user.getRole().name());
        }
        if (user.getTenantId() != null) {
            claims.put("tenant", user.getTenantId());
        }

        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .subject(user.getUsername())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String jwt) {
        return extractClaim(jwt, Claims::getSubject);
    }

    public String extractTokenType(String jwt) {
        return extractClaim(jwt, claims -> claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    public boolean isAccessToken(String jwt) {
        String type = extractTokenType(jwt);
        // Tokens issued before token_type claim: treat as access
        return type == null || TYPE_ACCESS.equals(type);
    }

    public boolean isRefreshToken(String jwt) {
        return TYPE_REFRESH.equals(extractTokenType(jwt));
    }

    public boolean validateJwt(String jwt, UserDetails userDetails) {
        final String userName = extractUsername(jwt);
        return userName.equals(userDetails.getUsername()) && !isTokenExpired(jwt);
    }

    public boolean validateAccessToken(String jwt, UserDetails userDetails) {
        return validateJwt(jwt, userDetails) && isAccessToken(jwt);
    }

    public boolean validateRefreshToken(String jwt, UserDetails userDetails) {
        return validateJwt(jwt, userDetails) && isRefreshToken(jwt);
    }

    private boolean isTokenExpired(String jwt) {
        return extractExpiration(jwt).before(new Date());
    }

    private Date extractExpiration(String jwt) {
        return extractClaim(jwt, Claims::getExpiration);
    }

    private <T> T extractClaim(String jwt, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(jwt);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    /** Utility for generating a Base64 secret (docs / ops). */
    public static String generateRandomBase64Secret() {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
