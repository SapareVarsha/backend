package com.pharma.auth.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        byte[] key = jwtSecret.getBytes();

        if (key.length < 32) {
            throw new IllegalArgumentException(
                    "HS256 requires a secret of at least 32 bytes");
        }

        return new SecretKeySpec(key, "HmacSHA256");
    }

    public String generateToken(String username, String role) {
        Instant now = Instant.now();

        JwtEncoder encoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(getSigningKey()));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiresAt(now.plusMillis(jwtExpirationMs))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }

    public String getUsernameFromToken(String token) {
        return getClaims(token).getSubject();
    }

    public String getRoleFromToken(String token) {
        return getClaims(token).getClaimAsString("role");
    }

    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Jwt getClaims(String token) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(getSigningKey())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                new JwtTimestampValidator(java.time.Duration.ZERO));

        return decoder.decode(token);
    }

    public long getExpirationMs() {
        return jwtExpirationMs;
    }
}
