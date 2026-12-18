package com.mylian.growtab.security;

import com.mylian.growtab.common.security.AuthenticatedUser;
import com.mylian.growtab.common.security.JwtProperties;
import com.mylian.growtab.common.security.JwtService;
import com.mylian.growtab.common.security.Role;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3ItZ3Jvd3RhYi10ZXN0cy0yNTZiaXQ=";
    private static final String OTHER_SECRET =
            "b3RoZXItand0LXNlY3JldC1rZXktZm9yLWdyb3d0YWItdGVzdHMtMjU2Yml0";

    private final JwtService jwtService = new JwtService(
            new JwtProperties(TEST_SECRET, Duration.ofDays(30))
    );

    @Test
    void generateAndParseValidToken() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateToken(userId, Role.USER);
        Optional<AuthenticatedUser> parsed = jwtService.parseToken(token);

        assertThat(parsed).contains(new AuthenticatedUser(userId, Role.USER));
    }

    @Test
    void generateAndParseAdminToken() {
        UUID adminId = UUID.randomUUID();

        String token = jwtService.generateToken(adminId, Role.ADMIN);
        Optional<AuthenticatedUser> parsed = jwtService.parseToken(token);

        assertThat(parsed).contains(new AuthenticatedUser(adminId, Role.ADMIN));
    }

    @Test
    void parseExpiredTokenReturnsEmpty() {
        JwtService expiredJwtService = new JwtService(
                new JwtProperties(TEST_SECRET, Duration.ofSeconds(-10))
        );
        String expiredToken = expiredJwtService.generateToken(UUID.randomUUID(), Role.USER);

        assertThat(jwtService.parseToken(expiredToken)).isEmpty();
    }

    @Test
    void parseInvalidOrWrongSignatureTokenReturnsEmpty() {
        JwtService otherKeyService = new JwtService(
                new JwtProperties(OTHER_SECRET, Duration.ofDays(30))
        );
        String foreignToken = otherKeyService.generateToken(UUID.randomUUID(), Role.ADMIN);

        assertThat(jwtService.parseToken("not-a-valid-jwt")).isEmpty();
        assertThat(jwtService.parseToken(foreignToken)).isEmpty();
    }
}