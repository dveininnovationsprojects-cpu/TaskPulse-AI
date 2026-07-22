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
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${jwt.secret.key}")
    private String secretKeyString;

    private SecretKey secretKey;


    private final long validityInMilliseconds = 2592000000L;

    public String createToken(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        logger.debug("Creating token for user: {}", user.getEmail());
        logger.debug("User authorities: {}", user.getAuthorities());
        logger.debug("Token will expire at: {}", validity);

        String token = Jwts.builder()
                .setSubject(user.getEmail())
                .claim("roles", user.getAuthorities())
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();

        logger.debug("Generated JWT token: {}", token);
        return token;
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(getSecretKey()).build().parseClaimsJws(token).getBody().getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSecretKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            logger.error("JWT token validation failed: {}", e.getMessage());
            return false;
        }
    }

    private SecretKey getSecretKey() {
        if (secretKey == null) {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(secretKeyString);
                this.secretKey = Keys.hmacShaKeyFor(keyBytes);
                logger.debug("JWT Secret Key initialized successfully.");
            } catch (IllegalArgumentException e) {
                logger.error("Error decoding JWT secret key. Ensure it's a valid Base64 string: {}", e.getMessage());
                throw new RuntimeException("Invalid JWT secret key configuration.", e);
            }
        }
        return secretKey;
    }
}
