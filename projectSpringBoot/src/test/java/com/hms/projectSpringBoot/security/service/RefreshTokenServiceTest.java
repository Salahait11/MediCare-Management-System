package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.entity.RefreshToken;
import com.hms.projectSpringBoot.security.repository.RefreshTokenRepository;
import com.hms.projectSpringBoot.security.service.RefreshTokenService.RefreshTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository repository;

    private RefreshTokenService service;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenService(repository, 7L * 24 * 3600 * 1000);
    }

    @Test
    void hashTokenIsStableAndHex64() {
        String h1 = RefreshTokenService.hashToken("raw-token-abc");
        String h2 = RefreshTokenService.hashToken("raw-token-abc");
        assertEquals(h1, h2);
        assertEquals(64, h1.length());
        assertNotEquals(h1, RefreshTokenService.hashToken("other"));
    }

    @Test
    void storePersistsHashNotRawToken() {
        when(repository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        service.store(42L, "my-raw-refresh-jwt");

        ArgumentCaptor<RefreshToken> cap = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(cap.capture());
        RefreshToken saved = cap.getValue();
        assertEquals(42L, saved.getUserId());
        assertEquals(RefreshTokenService.hashToken("my-raw-refresh-jwt"), saved.getTokenHash());
        assertFalse(saved.getTokenHash().contains("my-raw"));
        assertNotNull(saved.getExpiresAt());
        assertNull(saved.getRevokedAt());
    }

    @Test
    void consumeForRotationRevokesOldAndStoresNew() {
        RefreshToken existing = new RefreshToken();
        existing.setId(1L);
        existing.setUserId(7L);
        existing.setTokenHash(RefreshTokenService.hashToken("old-token"));
        existing.setExpiresAt(LocalDateTime.now().plusDays(1));
        existing.setCreatedAt(LocalDateTime.now().minusHours(1));

        when(repository.findByTokenHash(RefreshTokenService.hashToken("old-token")))
                .thenReturn(Optional.of(existing));
        when(repository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        long userId = service.consumeForRotation("old-token", "new-token");

        assertEquals(7L, userId);
        assertNotNull(existing.getRevokedAt());
        assertEquals(RefreshTokenService.hashToken("new-token"), existing.getReplacedByHash());
        verify(repository, atLeast(2)).save(any(RefreshToken.class));
    }

    @Test
    void reuseOfRevokedTokenRevokesAllSessions() {
        RefreshToken existing = new RefreshToken();
        existing.setUserId(9L);
        existing.setTokenHash(RefreshTokenService.hashToken("stolen"));
        existing.setExpiresAt(LocalDateTime.now().plusDays(1));
        existing.setRevokedAt(LocalDateTime.now().minusMinutes(5));
        existing.setCreatedAt(LocalDateTime.now().minusDays(1));

        when(repository.findByTokenHash(RefreshTokenService.hashToken("stolen")))
                .thenReturn(Optional.of(existing));
        when(repository.revokeAllActiveForUser(eq(9L), any(LocalDateTime.class))).thenReturn(3);

        RefreshTokenException ex = assertThrows(RefreshTokenException.class,
                () -> service.consumeForRotation("stolen", "new"));
        assertTrue(ex.getMessage().toLowerCase().contains("reuse"));
        verify(repository).revokeAllActiveForUser(eq(9L), any(LocalDateTime.class));
    }

    @Test
    void unknownTokenFails() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.empty());
        assertThrows(RefreshTokenException.class,
                () -> service.consumeForRotation("never-issued", "new"));
    }

    @Test
    void expiredTokenFails() {
        RefreshToken existing = new RefreshToken();
        existing.setUserId(1L);
        existing.setTokenHash(RefreshTokenService.hashToken("old"));
        existing.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        existing.setCreatedAt(LocalDateTime.now().minusDays(8));

        when(repository.findByTokenHash(any())).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(RefreshTokenException.class,
                () -> service.consumeForRotation("old", "new"));
        assertNotNull(existing.getRevokedAt());
    }

    @Test
    void revokeMarksToken() {
        RefreshToken existing = new RefreshToken();
        existing.setTokenHash(RefreshTokenService.hashToken("tok"));
        existing.setUserId(1L);
        existing.setExpiresAt(LocalDateTime.now().plusDays(1));
        existing.setCreatedAt(LocalDateTime.now());

        when(repository.findByTokenHash(RefreshTokenService.hashToken("tok")))
                .thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.revoke("tok");
        assertNotNull(existing.getRevokedAt());
    }
}
