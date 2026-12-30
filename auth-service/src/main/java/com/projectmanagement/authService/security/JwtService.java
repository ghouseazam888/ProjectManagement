
package com.projectmanagement.authService.security;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import com.projectmanagement.authService.entity.User;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));
    }

    // Generate access token
    public String generateAccessToken(User user) {

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole())
                .claim("tokenType", "access")
                .claim("tokenVersion", user.getTokenVersion())
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis() + accessTokenExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    // Generate refresh token
    public String generateRefreshToken(User user) {

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("tokenType", "refresh")
                .claim("tokenVersion", user.getTokenVersion())
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    // Extract token version
    public Long extractTokenVersion(String token) {
        Object version = getClaims(token).get("tokenVersion");

        if (version instanceof Number number) {
            return number.longValue();
        }

        return null;
    }

    // Extract email
    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    // Extract role
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Extract JWT ID
    public String extractTokenId(String token) {
        return getClaims(token).getId();
    }

    // Validate access token
    public boolean isAccessTokenValid(String token) {
        try {
            Claims claims = getClaims(token);

            return "access".equals(
                    claims.get("tokenType", String.class));

        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    // Validate refresh token
    public boolean isRefreshTokenValid(String token) {
        try {
            Claims claims = getClaims(token);

            return "refresh".equals(
                    claims.get("tokenType", String.class));

        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    // Extract JWT claims
    private Claims getClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
