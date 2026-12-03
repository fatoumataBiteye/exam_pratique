package sn.isep.edu.EXAM_PRATIQUE_ISEP.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.User;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

/**
 * Service responsable de la génération et de la validation stricte des jetons JWT (HS256).
 */
@Service
public class JwtService {

    private static final int MIN_KEY_BYTES = 32;
    private static final String EXPECTED_ALGORITHM = "HS256";

    private final JwtProperties properties;
    private final Clock clock;
    private SecretKey secretKey;

    public JwtService(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @PostConstruct
    void init() {
        String rawSecret = properties.getSecretBase64();
        if (rawSecret == null || rawSecret.isBlank()) {
            throw new IllegalStateException("La variable JWT_SECRET_BASE64 est obligatoire.");
        }
        byte[] decodedKey;
        try {
            decodedKey = Base64.getDecoder().decode(rawSecret.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("JWT_SECRET_BASE64 doit être encodée en Base64 valide.", ex);
        }
        if (decodedKey.length < MIN_KEY_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET_BASE64 doit contenir au moins 32 octets aléatoires après décodage.");
        }
        if (properties.getTtlSeconds() <= 0) {
            throw new IllegalStateException("JWT_TTL_SECONDS doit être strictement positif.");
        }
        this.secretKey = Keys.hmacShaKeyFor(decodedKey);
    }

    public long getTtlSeconds() {
        return properties.getTtlSeconds();
    }

    public String generateToken(User user) {
        Instant now = clock.instant();
        Instant expiration = now.plusSeconds(properties.getTtlSeconds());
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public Long extractAndValidateUserId(String token) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(secretKey)
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token);

        String alg = jws.getHeader().getAlgorithm();
        if (!EXPECTED_ALGORITHM.equals(alg)) {
            throw new JwtException("Algorithme JWT non autorisé");
        }

        Claims claims = jws.getPayload();
        if (claims.getIssuedAt() == null || claims.getExpiration() == null || claims.getSubject() == null) {
            throw new JwtException("Claims JWT obligatoires manquants");
        }

        try {
            return Long.parseLong(claims.getSubject());
        } catch (NumberFormatException ex) {
            throw new JwtException("Sujet JWT invalide", ex);
        }
    }
}
