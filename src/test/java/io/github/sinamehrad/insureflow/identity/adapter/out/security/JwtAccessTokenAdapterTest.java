package io.github.sinamehrad.insureflow.identity.adapter.out.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtAccessTokenAdapterTest {

    private static final String ISSUER = "insureflow";

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    private static final Duration TTL = Duration.ofMinutes(15);

    private JwtAccessTokenAdapter tokenAdapter;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        byte[] keyBytes = new byte[32];
        Arrays.fill(keyBytes, (byte) 0x42);

        SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

        JwtEncoder jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));

        jwtDecoder = createDecoder(secretKey, clock);

        tokenAdapter = new JwtAccessTokenAdapter(jwtEncoder, clock, ISSUER, TTL);
    }

    @Test
    void shouldGenerateValidJwt() {
        UserId userId = UserId.generate();

        AccessToken accessToken = tokenAdapter.generate(userId, UserRole.CUSTOMER);

        assertNotNull(accessToken);
        assertNotNull(accessToken.value());
        assertFalse(accessToken.value().isBlank());

        Jwt jwt = jwtDecoder.decode(accessToken.value());

        assertNotNull(jwt);
    }

    @Test
    void shouldContainExpectedClaims() {
        UserId userId = UserId.generate();

        AccessToken accessToken = tokenAdapter.generate(userId, UserRole.CUSTOMER);

        Jwt jwt = jwtDecoder.decode(accessToken.value());

        assertEquals(ISSUER, jwt.getClaimAsString("iss"));

        assertEquals(userId.value().toString(), jwt.getSubject());

        assertEquals(List.of("CUSTOMER"), jwt.getClaim("roles"));
    }

    @Test
    void shouldSetCorrectIssuedAtAndExpiration() {
        UserId userId = UserId.generate();

        AccessToken accessToken = tokenAdapter.generate(userId, UserRole.CUSTOMER);

        Jwt jwt = jwtDecoder.decode(accessToken.value());

        assertAll(
                () -> assertEquals(NOW, jwt.getIssuedAt()),
                () -> assertEquals(NOW.plus(TTL), jwt.getExpiresAt()),
                () -> assertEquals(
                        NOW.plus(TTL),
                        accessToken.expiresAt()
                )
        );
    }

    @Test
    void shouldRejectTokenSignedWithDifferentKey() {
        AccessToken accessToken = tokenAdapter.generate(UserId.generate(), UserRole.CUSTOMER);

        byte[] differentKeyBytes = new byte[32];
        Arrays.fill(differentKeyBytes, (byte) 0x11);

        SecretKey differentKey = new SecretKeySpec(differentKeyBytes, "HmacSHA256");

        JwtDecoder differentDecoder = NimbusJwtDecoder
                .withSecretKey(differentKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        assertThrows(JwtException.class, () -> differentDecoder.decode(accessToken.value()));
    }

    @Test
    void shouldRejectZeroOrNegativeExpiration() {
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(new byte[32], "HmacSHA256")));

        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

        assertThrows(IllegalArgumentException.class, () -> new JwtAccessTokenAdapter(encoder, clock, ISSUER, Duration.ZERO));

        assertThrows(IllegalArgumentException.class, () -> new JwtAccessTokenAdapter(encoder, clock, ISSUER, Duration.ofSeconds(-1)));
    }

    private JwtDecoder createDecoder(SecretKey secretKey, Clock clock) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        JwtTimestampValidator timestampValidator = new JwtTimestampValidator();

        timestampValidator.setClock(clock);

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(timestampValidator, new JwtIssuerValidator(ISSUER)));

        return decoder;
    }

}
