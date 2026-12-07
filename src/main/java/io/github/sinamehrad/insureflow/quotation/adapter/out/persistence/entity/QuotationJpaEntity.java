package io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.entity;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "quotations")
public class QuotationJpaEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 30)
    private VehicleType vehicleType;

    @Column(name = "manufacturing_year", nullable = false)
    private int manufacturingYear;

    @Column(name = "no_claim_discount_percentage", nullable = false)
    private int noClaimDiscountPercentage;

    @Column(name = "previous_claims_count", nullable = false)
    private int previousClaimsCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @OneToMany(
            mappedBy = "quotation",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<InsuranceOfferJpaEntity> offers = new ArrayList<>();

    protected QuotationJpaEntity() {
    }

    public QuotationJpaEntity(
            UUID id,
            UUID customerId,
            VehicleType vehicleType,
            int manufacturingYear,
            int noClaimDiscountPercentage,
            int previousClaimsCount,
            Instant createdAt,
            Instant expiresAt
    ) {
        this.id = id;
        this.customerId = customerId;
        this.vehicleType = vehicleType;
        this.manufacturingYear = manufacturingYear;
        this.noClaimDiscountPercentage = noClaimDiscountPercentage;
        this.previousClaimsCount = previousClaimsCount;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public void addOffer(InsuranceOfferJpaEntity offer) {
        offers.add(offer);
        offer.setQuotation(this);
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public int getManufacturingYear() {
        return manufacturingYear;
    }

    public int getNoClaimDiscountPercentage() {
        return noClaimDiscountPercentage;
    }

    public int getPreviousClaimsCount() {
        return previousClaimsCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public List<InsuranceOfferJpaEntity> getOffers() {
        return List.copyOf(offers);
    }

}
