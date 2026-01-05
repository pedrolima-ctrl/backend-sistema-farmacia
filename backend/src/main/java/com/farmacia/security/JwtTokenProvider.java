package com.farmacia.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expires-in}")
    private String jwtExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = calculateExpiryDate(now);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Date calculateExpiryDate(Date now) {
        String expiration = jwtExpiration.toLowerCase();
        long milliseconds = now.getTime();

        if (expiration.endsWith("h")) {
            int hours = Integer.parseInt(expiration.substring(0, expiration.length() - 1));
            milliseconds += hours * 60 * 60 * 1000;
        } else if (expiration.endsWith("m")) {
            int minutes = Integer.parseInt(expiration.substring(0, expiration.length() - 1));
            milliseconds += minutes * 60 * 1000;
        } else if (expiration.endsWith("d")) {
            int days = Integer.parseInt(expiration.substring(0, expiration.length() - 1));
            milliseconds += days * 24 * 60 * 60 * 1000;
        } else {
            // Default 1 hora
            milliseconds += 60 * 60 * 1000;
        }

        return new Date(milliseconds);
    }
}

