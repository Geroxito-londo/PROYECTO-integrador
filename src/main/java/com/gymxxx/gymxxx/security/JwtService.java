package com.gymxxx.gymxxx.security;

import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    private final String jwtSecret;
    private final long accessTokenExpirationMinutes;
    private final long refreshTokenExpirationDays;

    public JwtService(
            @Value("${security.jwt.secret}") String jwtSecret,
            @Value("${security.jwt.access-token-expiration-minutes}") long accessTokenExpirationMinutes,
            @Value("${security.jwt.refresh-token-expiration-days}") long refreshTokenExpirationDays
    ) {
        this.jwtSecret = jwtSecret;
        this.accessTokenExpirationMinutes = accessTokenExpirationMinutes;
        this.refreshTokenExpirationDays = refreshTokenExpirationDays;
    }

    public String generateAccessToken(User user) {
        Map<String, Object> claims = buildBaseClaims(user);
        claims.put("type", "access");
        return buildToken(user.getEmail(), claims, Duration.ofMinutes(accessTokenExpirationMinutes));
    }

    public String generateRefreshToken(User user) {
        Map<String, Object> claims = buildBaseClaims(user);
        claims.put("type", "refresh");
        return buildToken(user.getEmail(), claims, Duration.ofDays(refreshTokenExpirationDays));
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails, String expectedType) {
        Claims claims = extractAllClaims(token);
        String tokenType = claims.get("type", String.class);
        return expectedType.equals(tokenType)
                && userDetails.getUsername().equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
    }

    private String buildToken(String subject, Map<String, Object> claims, Duration duration) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(subject)
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(duration)))
                .signWith(getSigningKey())
                .compact();
    }

    private Map<String, Object> buildBaseClaims(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());
        claims.put("rol", user.getRol().name());
        claims.put("membresiaActiva", user.tieneMembresiaActiva());
        return claims;
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
        }
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}
