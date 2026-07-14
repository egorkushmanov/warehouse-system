package com.warehouse.system.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider("test-secret-key-for-unit-and-integration-tests-only-1234567890", 3600000);
    }

    @Test
    void generateAndValidateToken() {
        String token = tokenProvider.generateToken("user@shop.com", "ADMIN");
        assertThat(token).isNotNull();
        assertThat(tokenProvider.validateToken(token)).isTrue();
    }

    @Test
    void getEmailFromToken() {
        String token = tokenProvider.generateToken("user@shop.com", "USER");
        String email = tokenProvider.getEmailFromToken(token);
        assertThat(email).isEqualTo("user@shop.com");
    }

    @Test
    void validateInvalidToken_ReturnsFalse() {
        assertThat(tokenProvider.validateToken("invalid-token")).isFalse();
    }

    @Test
    void validateExpiredToken_ReturnsFalse() {
        JwtTokenProvider shortLived = new JwtTokenProvider("test-secret-key-for-unit-and-integration-tests-only-1234567890", 1);
        String token = shortLived.generateToken("user@shop.com", "USER");
        assertThat(shortLived.validateToken(token)).isFalse();
    }
}
