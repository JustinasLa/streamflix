package com.nhlstenden.streamflix.security;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtServiceTest
{
    private static final String TEST_SECRET = "test-secret-key-at-least-32-bytes-long";
    private static final long EXPECTED_LIFETIME_SECONDS = 3600L;

    private JwtDecoder jwtDecoder;
    private JwtService jwtService;

    @BeforeEach
    void setUp()
    {
        SecurityConfiguration securityConfiguration = new SecurityConfiguration(TEST_SECRET);

        this.jwtDecoder = securityConfiguration.jwtDecoder();
        this.jwtService = new JwtService(securityConfiguration.jwtEncoder());
    }

    @Test
    void createToken_withAccountIdAndRole_decodesWithExpectedSubjectRoleAndExpiry()
    {
        Instant beforeCreation = Instant.now().minusSeconds(1);
        String token = this.jwtService.createToken(42, "USER");
        Instant afterCreation = Instant.now().plusSeconds(1);

        Jwt decodedJwt = this.jwtDecoder.decode(token);

        assertEquals("42", decodedJwt.getSubject());
        assertEquals("USER", decodedJwt.getClaimAsString("role"));
        assertNotNull(decodedJwt.getIssuedAt());
        assertNotNull(decodedJwt.getExpiresAt());
        assertEquals(
            EXPECTED_LIFETIME_SECONDS,
            Duration.between(decodedJwt.getIssuedAt(), decodedJwt.getExpiresAt()).getSeconds());
        assertFalse(decodedJwt.getExpiresAt().isBefore(beforeCreation.plusSeconds(EXPECTED_LIFETIME_SECONDS)));
        assertFalse(decodedJwt.getExpiresAt().isAfter(afterCreation.plusSeconds(EXPECTED_LIFETIME_SECONDS)));
        assertEquals(EXPECTED_LIFETIME_SECONDS, this.jwtService.getTokenLifetimeSeconds());
    }
}
