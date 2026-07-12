package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Core JWT access/refresh behaviour used by auth filters and refresh rotation.
 */
class JwtServiceTest {

    private static final String STRONG_SECRET =
            "xK9$mP2vL8nQ4wR7tY1uI0oP3aS6dF9gH2jK5lZ8xC1vB4nM7";

    private JwtService jwtService;
    private User doctor;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(STRONG_SECRET, false, 900_000L, 7 * 24 * 3_600_000L);
        doctor = new User();
        doctor.setId(42L);
        doctor.setEmail("dr.benali@clinique-atlas.ma");
        doctor.setName("Dr Benali");
        doctor.setRole(Role.DOCTOR);
        doctor.setPassword("encoded");
    }

    @Test
    void generateAccessToken_isValidAccessForUser() {
        String token = jwtService.generateAccessToken(doctor);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("dr.benali@clinique-atlas.ma", jwtService.extractUsername(token));
        assertTrue(jwtService.isAccessToken(token));
        assertFalse(jwtService.isRefreshToken(token));
        assertTrue(jwtService.validateAccessToken(token, doctor));
        assertFalse(jwtService.validateRefreshToken(token, doctor));
    }

    @Test
    void generateRefreshToken_isValidRefreshOnly() {
        String token = jwtService.generateRefreshToken(doctor);

        assertTrue(jwtService.isRefreshToken(token));
        assertFalse(jwtService.isAccessToken(token));
        assertTrue(jwtService.validateRefreshToken(token, doctor));
        assertFalse(jwtService.validateAccessToken(token, doctor));
    }

    @Test
    void validateJwt_rejectsOtherUser() {
        String token = jwtService.generateAccessToken(doctor);

        User other = new User();
        other.setEmail("patient@clinique-atlas.ma");
        other.setRole(Role.PATIENT);
        other.setPassword("x");

        assertFalse(jwtService.validateAccessToken(token, other));
    }

    @Test
    void expiredAccessToken_isRejected() throws InterruptedException {
        JwtService shortLived = new JwtService(STRONG_SECRET, false, 1L, 7 * 24 * 3_600_000L);
        String token = shortLived.generateAccessToken(doctor);
        Thread.sleep(50);
        // jjwt throws on parse when expired — treated as invalid by the auth filter path
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class,
                () -> shortLived.validateAccessToken(token, doctor));
    }

    @Test
    void generateJwt_aliasMatchesAccessTokenSubject() {
        String viaAlias = jwtService.generateJwt(doctor);
        assertEquals(doctor.getUsername(), jwtService.extractUsername(viaAlias));
        assertTrue(jwtService.isAccessToken(viaAlias));
    }
}
