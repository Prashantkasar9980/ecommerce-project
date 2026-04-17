package com.ecommerce.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // ✅ Static secret key for HS256 (256-bit)
    private final Key key = Keys.hmacShaKeyFor(
            "THIS_IS_A_SUPER_SECRET_256_BIT_KEY_FOR_ECOMMERCE_APP".getBytes()
    );

    // Token expiration time (1 hour)
    private final long EXPIRATION_TIME = 60 * 60 * 1000;

    // Generate JWT token with email and optional role
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role) // optional, useful for role-based checks
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extract email from token
    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    // Extract role from token
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Validate token for expiry and signature
    public boolean validateToken(String token) {
        try {
            getClaims(token); // will throw exception if invalid
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    // Check if token is expired
    public boolean isExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    // Internal method to get claims from JWT
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}