package io.github.sinamehrad.insureflow.quotation.domain.model;

import java.util.Objects;

public record VehicleInformation(VehicleType vehicleType,
                                 int manufacturingYear,
                                 int noClaimDiscountPercentage,
                                 int previousClaimsCount) {

    private static final int MIN_MANUFACTURING_YEAR = 1900;
    private static final int MAX_NO_CLAIM_DISCOUNT = 70;

    public VehicleInformation {
        Objects.requireNonNull(vehicleType, "Vehicle type cannot be null");

        if (manufacturingYear < MIN_MANUFACTURING_YEAR) {
            throw new IllegalArgumentException("Invalid manufacturing year");
        }

        if (noClaimDiscountPercentage < 0 || noClaimDiscountPercentage > MAX_NO_CLAIM_DISCOUNT) {
            throw new IllegalArgumentException("Invalid no-claim discount percentage");
        }

        if (previousClaimsCount < 0) {
            throw new IllegalArgumentException("Previous claims count cannot be negative");
        }
    }

}
