package br.com.bw.backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceMissedCoverageTest {

    @Test
    void rejectsSignedTokenWithoutPerfilClaim() {
        String secret = "01234567890123456789012345678901";
        Date now = new Date();
        String token = Jwts.builder()
                .subject("42")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 60_000))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertTrue(new JwtService(secret, 1).validar(token).isEmpty());
    }
}
