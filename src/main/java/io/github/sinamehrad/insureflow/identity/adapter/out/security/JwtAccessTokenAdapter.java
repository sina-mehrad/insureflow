package io.github.sinamehrad.insureflow.identity.adapter.out.security;

import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.application.port.out.AccessTokenGenerator;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public final class JwtAccessTokenAdapter implements AccessTokenGenerator {

    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final String issuer;
    private final Duration accessTokenTtl;

    public JwtAccessTokenAdapter(JwtEncoder jwtEncoder,
                                 Clock clock,
                                 @Value("${insureflow.security.jwt.issuer}") String issuer,
                                 @Value("${insureflow.security.jwt.access-token-ttl:15m}")
                                 Duration accessTokenTtl) {
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.issuer = issuer;
        this.accessTokenTtl = accessTokenTtl;

        if (accessTokenTtl.isNegative() || accessTokenTtl.isZero()) {
            throw new IllegalArgumentException("JWT expiration must be positive");
        }
    }

    @Override
    public AccessToken generate(UserId userId, UserRole role) {
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(accessTokenTtl);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .subject(userId.value().toString())
                .claim("roles", List.of(role.name()))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new AccessToken(token, expiresAt);
    }

}
