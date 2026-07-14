package com.nexora.taskpulseai.config;

import com.nexora.taskpulseai.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.nio.charset.StandardCharsets;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret.key}")
    private String secretKeyString;

    private SecretKey secretKey;

    private final long validityInMilliseconds = 3600000; // 1h

    public String createToken(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("roles", user.getAuthorities())
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSecretKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private SecretKey getSecretKey() {
        if (secretKey == null) {
            byte[] keyBytes;
            try {
                // Manual Hex String to byte array decoding to avoid "Cannot resolve symbol HEX"
                int len = secretKeyString.length();
                keyBytes = new byte[len / 2];
                for (int i = 0; i < len; i += 2) {
                    keyBytes[i / 2] = (byte) ((Character.digit(secretKeyString.charAt(i), 16) << 4)
                            + Character.digit(secretKeyString.charAt(i+1), 16));
                }
            } catch (Exception e) {
                // Safe fallback to raw bytes if string format changes
                keyBytes = secretKeyString.getBytes(StandardCharsets.UTF_8);
            }
            this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
        return secretKey;
    }
}