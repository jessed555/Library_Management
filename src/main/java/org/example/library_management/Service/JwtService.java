package org.example.library_management.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.Entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /** The subject is the user id, not the email, so a token keeps working after the email is changed. */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiration = new Date(
                now.getTime() + expirationMs
        );

        log.debug("Generating JWT for userId={}, expMs={}", user.getId(), expirationMs);

        return Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Checks the signature and expiry, then returns the user id.
     *
     * @throws io.jsonwebtoken.JwtException if the token is expired, malformed or has a bad signature
     * @throws IllegalArgumentException     if the token is empty or the subject is not a user id
     */
    public Long extractUserId(String token) {
        String subject = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        return Long.valueOf(subject);
    }
}
