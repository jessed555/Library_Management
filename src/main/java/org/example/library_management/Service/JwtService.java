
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

    public String generateToken(User user) {
        Date now = new Date();
        Date expiration = new Date(
                now.getTime() + expirationMs
        );

        log.debug("Generating JWT for userId={}, email={}, expMs={}",
                user.getId(), user.getEmail(), expirationMs);

        String token = Jwts.builder()
                .subject(user.getEmail())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();

        log.debug("JWT generated successfully for email={} (token not logged)", user.getEmail());
        return token;
    }

    public String extractUsername(String token) {
        log.debug("Extracting username from JWT (token not logged)");
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenValid(String token, User user) {
        String username = extractUsername(token);
        boolean valid = username.equals(user.getEmail());

        log.debug("JWT validation result valid={} for userId={}, email={}",
                valid, user.getId(), user.getEmail());

        return valid;
    }

}
