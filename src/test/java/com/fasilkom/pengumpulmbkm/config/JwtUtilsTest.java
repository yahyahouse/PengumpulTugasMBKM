package com.fasilkom.pengumpulmbkm.config;

import com.fasilkom.pengumpulmbkm.model.UserDetailsImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private static final String SECRET = "superSecretKeyIsTooShortAndWeNeedALongerOneForHS512AlgorithmToWorkCorrectly";

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 60_000);
        jwtUtils.init();
    }

    private Authentication authFor(String username) {
        UserDetailsImpl principal = new UserDetailsImpl("id-1", username, "mail@test.com", "pw", Collections.emptyList());
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    void generateToken_thenValidateAndReadUsername() {
        String token = jwtUtils.generateJwtToken(authFor("alice"));

        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("alice", jwtUtils.getUsernameFromJwtToken(token));
    }

    @Test
    void generateToken_nullAuthentication_throws() {
        assertThrows(IllegalArgumentException.class, () -> jwtUtils.generateJwtToken(null));
    }

    @Test
    void generateToken_nullPrincipal_throws() {
        Authentication auth = new UsernamePasswordAuthenticationToken(null, null);
        assertThrows(IllegalArgumentException.class, () -> jwtUtils.generateJwtToken(auth));
    }

    @Test
    void validate_malformedToken_returnsFalse() {
        assertFalse(jwtUtils.validateJwtToken("not-a-jwt"));
    }

    @Test
    void validate_emptyToken_returnsFalse() {
        assertFalse(jwtUtils.validateJwtToken(""));
    }

    @Test
    void validate_expiredToken_returnsFalse() {
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", -1_000);
        String token = jwtUtils.generateJwtToken(authFor("bob"));

        assertFalse(jwtUtils.validateJwtToken(token));
    }

    @Test
    void validate_tokenSignedWithOtherKey_returnsFalse() {
        String token = Jwts.builder()
                .subject("mallory")
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor((SECRET + "-other").getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS512)
                .compact();

        assertFalse(jwtUtils.validateJwtToken(token));
    }
}
