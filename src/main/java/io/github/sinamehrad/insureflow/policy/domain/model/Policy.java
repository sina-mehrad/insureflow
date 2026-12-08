package io.github.sinamehrad.insureflow.policy.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Policy {

    private final UUID id;
    private final String policyNumber;
    private final UUID customerId;
    private final UUID quotationId;
    private final UUID offerId;
    private final BigDecimal premium;
    private final PolicyStatus status;
    private final Instant issuedAt;
    private final LocalDate coverageStart;
    private final LocalDate coverageEnd;

    private Policy(UUID id,
                   String policyNumber,
                   UUID customerId,
                   UUID quotationId,
                   UUID offerId,
                   BigDecimal premium,
                   PolicyStatus status,
                   Instant issuedAt,
                   LocalDate coverageStart,
                   LocalDate coverageEnd) {
        this.id = Objects.requireNonNull(id);
        this.policyNumber = Objects.requireNonNull(policyNumber);
        this.customerId = Objects.requireNonNull(customerId);
        this.quotationId = Objects.requireNonNull(quotationId);
        this.offerId = Objects.requireNonNull(offerId);
        this.premium = Objects.requireNonNull(premium);
        this.status = Objects.requireNonNull(status);
        this.issuedAt = Objects.requireNonNull(issuedAt);
        this.coverageStart = Objects.requireNonNull(coverageStart);
        this.coverageEnd = Objects.requireNonNull(coverageEnd);

        if (policyNumber.isBlank()) {
            throw new IllegalArgumentException("Policy number cannot be blank");
        }

        if (premium.signum() <= 0) {
            throw new IllegalArgumentException("Premium must be greater than zero");
        }

        if (!coverageEnd.isAfter(coverageStart)) {
            throw new IllegalArgumentException(
                    "Coverage end must be after coverage start"
            );
        }
    }

    public static Policy issue(UUID id,
                               String policyNumber,
                               UUID customerId,
                               UUID quotationId,
                               UUID offerId,
                               BigDecimal premium,
                               Instant issuedAt,
                               LocalDate coverageStart,
                               LocalDate coverageEnd) {
        return new Policy(
                id,
                policyNumber,
                customerId,
                quotationId,
                offerId,
                premium,
                PolicyStatus.ISSUED,
                issuedAt,
                coverageStart,
                coverageEnd
        );
    }

    public static Policy reconstitute(UUID id,
                                      String policyNumber,
                                      UUID customerId,
                                      UUID quotationId,
                                      UUID offerId,
                                      BigDecimal premium,
                                      PolicyStatus status,
                                      Instant issuedAt,
                                      LocalDate coverageStart,
                                      LocalDate coverageEnd) {
        return new Policy(
                id,
                policyNumber,
                customerId,
                quotationId,
                offerId,
                premium,
                status,
                issuedAt,
                coverageStart,
                coverageEnd
        );
    }

    public UUID getId() {
        return id;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public UUID getQuotationId() {
        return quotationId;
    }

    public UUID getOfferId() {
        return offerId;
    }

    public BigDecimal getPremium() {
        return premium;
    }

    public PolicyStatus getStatus() {
        return status;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public LocalDate getCoverageStart() {
        return coverageStart;
    }

    public LocalDate getCoverageEnd() {
        return coverageEnd;
    }

}
