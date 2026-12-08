package io.github.sinamehrad.insureflow.policy.adapter.out.persistence.entity;

import io.github.sinamehrad.insureflow.policy.domain.model.PolicyStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "policies")
public class PolicyJpaEntity {

    @Id
    private UUID id;

    @Column(name = "policy_number", nullable = false, length = 50)
    private String policyNumber;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "quotation_id", nullable = false)
    private UUID quotationId;

    @Column(name = "offer_id", nullable = false)
    private UUID offerId;

    @Column(
            name = "premium",
            nullable = false,
            precision = 19,
            scale = 0
    )
    private BigDecimal premium;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PolicyStatus status;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Column(name = "coverage_start", nullable = false)
    private LocalDate coverageStart;

    @Column(name = "coverage_end", nullable = false)
    private LocalDate coverageEnd;

    protected PolicyJpaEntity() {
    }

    public PolicyJpaEntity(UUID id,
                           String policyNumber,
                           UUID customerId,
                           UUID quotationId,
                           UUID offerId,
                           BigDecimal premium,
                           PolicyStatus status,
                           Instant issuedAt,
                           LocalDate coverageStart,
                           LocalDate coverageEnd) {
        this.id = id;
        this.policyNumber = policyNumber;
        this.customerId = customerId;
        this.quotationId = quotationId;
        this.offerId = offerId;
        this.premium = premium;
        this.status = status;
        this.issuedAt = issuedAt;
        this.coverageStart = coverageStart;
        this.coverageEnd = coverageEnd;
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
