package io.github.sinamehrad.insureflow.policy.adapter.in.web.dto.response;

import io.github.sinamehrad.insureflow.policy.domain.model.PolicyStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PolicyResponse(UUID id,
                             String policyNumber,
                             UUID quotationId,
                             UUID offerId,
                             BigDecimal premium,
                             PolicyStatus status,
                             Instant issuedAt,
                             LocalDate coverageStart,
                             LocalDate coverageEnd,
                             String currency) {
}
