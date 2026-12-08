package io.github.sinamehrad.insureflow.policy.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.policy.adapter.out.persistence.entity.PolicyJpaEntity;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;
import io.github.sinamehrad.insureflow.policy.domain.model.PolicyStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PolicyPersistenceMapperTest {

    @Test
    void shouldMapPolicyToEntityAndBack() {
        UUID policyId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        UUID quotationId = UUID.randomUUID();
        UUID offerId = UUID.randomUUID();

        String policyNumber = "POL-20261207-550E8400E29B41D4A716446655440000";

        BigDecimal premium = new BigDecimal("54560000");

        Instant issuedAt = Instant.parse("2026-12-07T16:00:00Z");

        LocalDate coverageStart = LocalDate.of(2027, 1, 1);
        LocalDate coverageEnd = LocalDate.of(2028, 1, 1);

        Policy policy = Policy.issue(
                policyId,
                policyNumber,
                customerId,
                quotationId,
                offerId,
                premium,
                issuedAt,
                coverageStart,
                coverageEnd);

        PolicyJpaEntity entity = PolicyPersistenceMapper.toEntity(policy);

        Policy restored = PolicyPersistenceMapper.toDomain(entity);

        assertAll(
                () -> assertEquals(policyId, restored.getId()),
                () -> assertEquals(policyNumber, restored.getPolicyNumber()),
                () -> assertEquals(customerId, restored.getCustomerId()),
                () -> assertEquals(quotationId, restored.getQuotationId()),
                () -> assertEquals(offerId, restored.getOfferId()),
                () -> assertEquals(premium, restored.getPremium()),
                () -> assertEquals(PolicyStatus.ISSUED, restored.getStatus()),
                () -> assertEquals(issuedAt, restored.getIssuedAt()),
                () -> assertEquals(coverageStart, restored.getCoverageStart()),
                () -> assertEquals(coverageEnd, restored.getCoverageEnd())
        );
    }

}
