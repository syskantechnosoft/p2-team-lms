package com.example.lms.common.security;

import com.example.lms.common.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;
    private UserPrincipal userPrincipal;

    @BeforeEach
    void setUp() {
        AppProperties properties = new AppProperties();
        properties.getJwt().setSecret("404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        properties.getJwt().setExpirationMs(3600000);
        properties.getJwt().setIssuer("test-lms");

        tokenProvider = new JwtTokenProvider(properties);

        userPrincipal = UserPrincipal.create(42L, "team-1", "testuser", "test@example.com", "pass", "Test User", true, Set.of("ROLE_LEARNER"));
    }

    @Test
    @DisplayName("Should generate a valid JWT and parse claims correctly")
    void testGenerateAndValidateToken() {
        String token = tokenProvider.generateToken(userPrincipal);
        assertNotNull(token);
        assertTrue(token.length() > 20);

        assertTrue(tokenProvider.validateToken(token));
        assertEquals("testuser", tokenProvider.getUsernameFromToken(token));
        assertEquals(42L, tokenProvider.getUserIdFromToken(token));
        assertEquals("team-1", tokenProvider.getTeamIdFromToken(token));
    }

    @Test
    @DisplayName("Should reject invalid or malformed tokens")
    void testInvalidToken() {
        assertFalse(tokenProvider.validateToken("invalid.jwt.token"));
        assertFalse(tokenProvider.validateToken(""));
    }
}
