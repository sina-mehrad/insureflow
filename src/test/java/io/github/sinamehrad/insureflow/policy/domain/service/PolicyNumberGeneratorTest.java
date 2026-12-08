package io.github.sinamehrad.insureflow.policy.domain.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PolicyNumberGeneratorTest {

    private final PolicyNumberGenerator generator = new PolicyNumberGenerator();

    @Test
    void shouldGeneratePolicyNumberUsingIdAndIssuanceDate() {
        UUID policyId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        Instant issuedAt = Instant.parse("2026-12-07T16:00:00Z");

        String result = generator.generate(policyId, issuedAt);

        assertEquals("POL-20261207-550E8400E29B41D4A716446655440000", result);
    }

}
