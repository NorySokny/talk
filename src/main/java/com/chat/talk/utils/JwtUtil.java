package com.chat.talk.utils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long jwtExpirationInMs;

    public JwtUtil(@Value("${app.jwtSecret}") String jwtSecret, @Value("${app.jwtExpirationInMs}") long jwtExpirationInMs) {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        this.jwtExpirationInMs = jwtExpirationInMs;
        System.out.println(jwtSecret);
        System.out.println(jwtExpirationInMs);
    }

    // ✅ Generate token
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);
            Map<String, Object> claims = new HashMap<>();
            claims.put(Claims.SUBJECT, username);
            claims.put(Claims.ISSUED_AT, now);
            claims.put(Claims.EXPIRATION, expiryDate);

            return Jwts.builder()
                .claims(claims)
                .signWith(key)
                .compact();
    }

    // ✅ Get username from token
    public String getUsernameFromJWT(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // ✅ Validate token
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException ex) {
            return false;
        }
    }

    // // ✅ Validate token
    // public Boolean validateToken(String token, User user) {
    //     final String username = getUsernameFromJWT(token);
    //     return (username.equals(user.getUsername()) && !isTokenExpired(token));
    // }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
