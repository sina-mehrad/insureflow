package io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "insurance_products")
public class InsuranceProductJpaEntity {

    @Id
    private UUID id;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "base_premium",
            nullable = false, precision = 19, scale = 0)
    private BigDecimal basePremium;

    @Column(name = "coverage_limit",
            nullable = false, precision = 19, scale = 0)
    private BigDecimal coverageLimit;

    @Column(nullable = false)
    private boolean active;

    protected InsuranceProductJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBasePremium() {
        return basePremium;
    }

    public BigDecimal getCoverageLimit() {
        return coverageLimit;
    }

    public boolean isActive() {
        return active;
    }

}
