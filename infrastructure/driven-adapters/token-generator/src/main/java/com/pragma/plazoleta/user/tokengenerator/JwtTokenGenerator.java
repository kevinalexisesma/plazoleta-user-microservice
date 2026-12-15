package com.pragma.plazoleta.user.tokengenerator;

import com.pragma.plazoleta.user.model.security.gateways.TokenGenerator;
import com.pragma.plazoleta.user.model.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Component
public class JwtTokenGenerator implements TokenGenerator {

    private static final String ROLE_CLAIM = "role";
    private static final String RESTAURANT_ID_CLAIM = "restaurantId";
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final MacAlgorithm SIGNATURE_ALGORITHM = MacAlgorithm.HS256;

    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    public JwtTokenGenerator(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") Duration expiration) {
        SecretKey secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
        this.jwtEncoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(SIGNATURE_ALGORITHM)
                .build();
        this.expiration = expiration;
    }

    @Override
    public String generate(User user) {
        Instant issuedAt = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(String.valueOf(user.getId()))
                .claim(ROLE_CLAIM, user.getRole().name())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(expiration));
        if (user.getRestaurantId() != null) {
            claims.claim(RESTAURANT_ID_CLAIM, user.getRestaurantId());
        }
        JwsHeader header = JwsHeader.with(SIGNATURE_ALGORITHM).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
