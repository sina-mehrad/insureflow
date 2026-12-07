package io.github.sinamehrad.insureflow.quotation.domain.model;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Quotation(UUID id,
                        UUID customerId,
                        VehicleInformation vehicle,
                        List<InsuranceOffer> offers,
                        Instant createdAt,
                        Instant expiresAt) {

    public Quotation {
        Objects.requireNonNull(id, "Quotation ID cannot be null");
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        Objects.requireNonNull(vehicle, "Vehicle information cannot be null");
        Objects.requireNonNull(createdAt, "Creation time cannot be null");
        Objects.requireNonNull(expiresAt, "Expiration time cannot be null");

        if (offers == null || offers.isEmpty()) {
            throw new IllegalArgumentException("Quotation must contain at least one offer");
        }

        if (!expiresAt.isAfter(createdAt)) {
            throw new IllegalArgumentException("Expiration time must be after creation time");
        }

        offers = List.copyOf(offers)
                .stream()
                .sorted(
                        Comparator.comparing(InsuranceOffer::finalPremium)
                                .thenComparing(InsuranceOffer::id)
                )
                .toList();
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

}
