package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.entity.RefreshToken;
import com.hms.projectSpringBoot.security.repository.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Persist + rotate + revoke refresh tokens (server-side).
 * <ul>
 *   <li>Store only SHA-256(hash) of the raw JWT</li>
 *   <li>On refresh: revoke old token and issue a new one (rotation)</li>
 *   <li>Reuse of a revoked token → revoke all active sessions for that user</li>
 * </ul>
 */
@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);

    private final RefreshTokenRepository repository;
    private final long refreshTokenExpirationMs;

    public RefreshTokenService(
            RefreshTokenRepository repository,
            @Value("${security.jwt.refresh-token-expiration-ms:604800000}") long refreshTokenExpirationMs) {
        this.repository = repository;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    public static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    @Transactional
    public RefreshToken store(Long userId, String rawRefreshToken) {
        RefreshToken entity = new RefreshToken();
        entity.setTokenHash(hashToken(rawRefreshToken));
        entity.setUserId(userId);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setExpiresAt(LocalDateTime.ofInstant(
                Instant.now().plusMillis(refreshTokenExpirationMs),
                ZoneId.systemDefault()));
        return repository.save(entity);
    }

    /**
     * Validate stored refresh token and mark it revoked, linking the replacement hash.
     *
     * @return userId if valid and active
     * @throws RefreshTokenException if invalid, expired, or reuse detected
     */
    @Transactional
    public long consumeForRotation(String rawRefreshToken, String newRawRefreshToken) {
        String hash = hashToken(rawRefreshToken);
        Optional<RefreshToken> opt = repository.findByTokenHash(hash);

        if (opt.isEmpty()) {
            throw new RefreshTokenException("Refresh token is not recognized (revoked or never issued)");
        }

        RefreshToken existing = opt.get();

        if (existing.isRevoked()) {
            // Reuse detection — possible token theft: kill all sessions for this user
            log.warn("Refresh token reuse detected for userId={} — revoking all sessions", existing.getUserId());
            repository.revokeAllActiveForUser(existing.getUserId(), LocalDateTime.now());
            throw new RefreshTokenException("Refresh token reuse detected; all sessions revoked");
        }

        if (existing.isExpired()) {
            existing.setRevokedAt(LocalDateTime.now());
            repository.save(existing);
            throw new RefreshTokenException("Refresh token expired");
        }

        String newHash = hashToken(newRawRefreshToken);
        existing.setRevokedAt(LocalDateTime.now());
        existing.setReplacedByHash(newHash);
        repository.save(existing);

        RefreshToken replacement = new RefreshToken();
        replacement.setTokenHash(newHash);
        replacement.setUserId(existing.getUserId());
        replacement.setCreatedAt(LocalDateTime.now());
        replacement.setExpiresAt(LocalDateTime.ofInstant(
                Instant.now().plusMillis(refreshTokenExpirationMs),
                ZoneId.systemDefault()));
        repository.save(replacement);

        return existing.getUserId();
    }

    @Transactional
    public void revoke(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        repository.findByTokenHash(hashToken(rawRefreshToken)).ifPresent(t -> {
            if (!t.isRevoked()) {
                t.setRevokedAt(LocalDateTime.now());
                repository.save(t);
            }
        });
    }

    @Transactional
    public int revokeAllForUser(Long userId) {
        if (userId == null) {
            return 0;
        }
        return repository.revokeAllActiveForUser(userId, LocalDateTime.now());
    }

    @Transactional
    public int purgeOld(LocalDateTime cutoff) {
        return repository.deleteExpiredOrRevokedBefore(cutoff);
    }

    public static class RefreshTokenException extends RuntimeException {
        public RefreshTokenException(String message) {
            super(message);
        }
    }
}
