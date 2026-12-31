package org.example.library_management.Service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.library_management.Entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "VGhpc0lzQVRlc3RTZWNyZXRLZXlGb3JMaWJyYXJ5TWFuYWdlbWVudA==";
    private static final String OTHER_SECRET = "QW5vdGhlclRlc3RTZWNyZXRLZXlGb3JMaWJyYXJ5TWFuYWdlbWVudA==";

    private JwtService jwtService(String secret, long expirationMs) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", secret);
        ReflectionTestUtils.setField(service, "expirationMs", expirationMs);
        return service;
    }

    private User user() {
        User user = new User();
        user.setId(42L);
        user.setEmail("user@test.com");
        return user;
    }

    @Test
    void tokenContainsTheUserId() {
        JwtService service = jwtService(SECRET, 60_000);
        assertEquals(42L, service.extractUserId(service.generateToken(user())));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService service = jwtService(SECRET, -60_000);
        String token = service.generateToken(user());
        assertThrows(ExpiredJwtException.class, () -> service.extractUserId(token));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String token = jwtService(OTHER_SECRET, 60_000).generateToken(user());
        assertThrows(JwtException.class, () -> jwtService(SECRET, 60_000).extractUserId(token));
    }

    @Test
    void malformedTokenIsRejected() {
        assertThrows(JwtException.class, () -> jwtService(SECRET, 60_000).extractUserId("not.a.token"));
    }

    @Test
    void tokenWhoseSubjectIsNotAnIdIsRejected() {
        // Tokens created before the subject was changed from the email to the user id
        String oldToken = Jwts.builder().subject("user@test.com")
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET))).compact();
        assertThrows(IllegalArgumentException.class, () -> jwtService(SECRET, 60_000).extractUserId(oldToken));
    }
}
