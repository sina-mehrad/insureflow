package io.github.sinamehrad.insureflow.quotation.domain.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record InsuranceOffer(UUID id,
                             UUID productId,
                             UUID companyId,
                             BigDecimal basePremium,
                             BigDecimal finalPremium,
                             BigDecimal coverageLimit) {

    public InsuranceOffer {
        Objects.requireNonNull(id, "Offer ID cannot be null");

        Objects.requireNonNull(productId, "Product ID cannot be null");

        Objects.requireNonNull(companyId, "Company ID cannot be null");

        validatePositive(basePremium, "Base premium");
        validatePositive(finalPremium, "Final premium");
        validatePositive(coverageLimit, "Coverage limit");
    }

    private static void validatePositive(BigDecimal amount, String field) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
    }

}
