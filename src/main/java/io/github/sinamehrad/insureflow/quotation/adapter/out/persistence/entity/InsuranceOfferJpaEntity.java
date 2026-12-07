package io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "insurance_offers")
public class InsuranceOfferJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quotation_id", nullable = false)
    private QuotationJpaEntity quotation;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(
            name = "base_premium",
            nullable = false,
            precision = 19,
            scale = 0
    )
    private BigDecimal basePremium;

    @Column(
            name = "final_premium",
            nullable = false,
            precision = 19,
            scale = 0
    )
    private BigDecimal finalPremium;

    @Column(
            name = "coverage_limit",
            nullable = false,
            precision = 19,
            scale = 0
    )
    private BigDecimal coverageLimit;

    protected InsuranceOfferJpaEntity() {
    }

    public InsuranceOfferJpaEntity(UUID id,
                                   UUID productId,
                                   UUID companyId,
                                   BigDecimal basePremium,
                                   BigDecimal finalPremium,
                                   BigDecimal coverageLimit) {
        this.id = id;
        this.productId = productId;
        this.companyId = companyId;
        this.basePremium = basePremium;
        this.finalPremium = finalPremium;
        this.coverageLimit = coverageLimit;
    }

    void setQuotation(QuotationJpaEntity quotation) {
        this.quotation = quotation;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public BigDecimal getBasePremium() {
        return basePremium;
    }

    public BigDecimal getFinalPremium() {
        return finalPremium;
    }

    public BigDecimal getCoverageLimit() {
        return coverageLimit;
    }

}
