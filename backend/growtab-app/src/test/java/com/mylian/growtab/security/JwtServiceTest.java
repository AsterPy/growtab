package com.mylian.growtab.security;

import com.mylian.growtab.common.security.AuthenticatedUser;
import com.mylian.growtab.common.security.JwtProperties;
import com.mylian.growtab.common.security.JwtService;
import com.mylian.growtab.common.security.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig(initializers = ConfigDataApplicationContextInitializer.class)
class JwtServiceTest {

    @Value("${jwt.secret}")
    private String testSecret;

    @Value("${jwt.other-secret}")
    private String otherSecret;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                new JwtProperties(testSecret, Duration.ofDays(30))
        );
    }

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
                new JwtProperties(testSecret, Duration.ofSeconds(-10))
        );
        String expiredToken = expiredJwtService.generateToken(UUID.randomUUID(), Role.USER);

        assertThat(jwtService.parseToken(expiredToken)).isEmpty();
    }

    @Test
    void parseInvalidOrWrongSignatureTokenReturnsEmpty() {
        JwtService otherKeyService = new JwtService(
                new JwtProperties(otherSecret, Duration.ofDays(30))
        );
        String foreignToken = otherKeyService.generateToken(UUID.randomUUID(), Role.ADMIN);

        assertThat(jwtService.parseToken("not-a-valid-jwt")).isEmpty();
        assertThat(jwtService.parseToken(foreignToken)).isEmpty();
    }
}