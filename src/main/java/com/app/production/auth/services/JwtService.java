package com.app.production.auth.services;

import com.app.production.staff.Staff;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final Key signingKey;
    private final long accessTokenExpirationMinutes;
    private final long refreshTokenExpirationDays;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration-minutes:60}") long accessTokenExpirationMinutes,
            @Value("${app.jwt.refresh-token-expiration-days:14}") long refreshTokenExpirationDays
    ) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret must contain at least 32 bytes");
        }

        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationMinutes = accessTokenExpirationMinutes;
        this.refreshTokenExpirationDays = refreshTokenExpirationDays;
    }

    public String generateAccessToken(Staff staff) {
        return generateToken(staff, "access", Instant.now().plusSeconds(accessTokenExpirationMinutes * 60));
    }

    public String generateRefreshToken(Staff staff) {
        return generateToken(staff, "refresh", Instant.now().plusSeconds(refreshTokenExpirationDays * 24 * 60 * 60));
    }

    private String generateToken(Staff staff, String tokenType, Instant expiresAt) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(staff.getEmail())
                .claim("staffId", staff.getId())
                .claim("role", staff.getRole().name())
                .claim("tokenType", tokenType)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isValidAccessToken(String token) {
        try {
            return "access".equals(extractClaims(token).get("tokenType", String.class));
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public boolean isValidRefreshToken(String token) {
        try {
            return "refresh".equals(extractClaims(token).get("tokenType", String.class));
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationMinutes * 60;
    }
}
