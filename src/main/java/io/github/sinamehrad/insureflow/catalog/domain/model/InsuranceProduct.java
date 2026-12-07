package io.github.sinamehrad.insureflow.catalog.domain.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record InsuranceProduct(UUID id,
                               UUID companyId,
                               String code,
                               String name,
                               BigDecimal basePremium,
                               BigDecimal coverageLimit,
                               boolean active) {

    public InsuranceProduct {
        Objects.requireNonNull(id, "Product ID cannot be null");
        Objects.requireNonNull(companyId, "Company ID cannot be null");

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Product code cannot be blank");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }

        if (basePremium == null || basePremium.signum() <= 0) {
            throw new IllegalArgumentException("Base premium must be positive");
        }

        if (coverageLimit == null || coverageLimit.signum() <= 0) {
            throw new IllegalArgumentException("Coverage limit must be positive");
        }

        code = code.strip().toUpperCase(Locale.ROOT);
        name = name.strip();
    }

}
