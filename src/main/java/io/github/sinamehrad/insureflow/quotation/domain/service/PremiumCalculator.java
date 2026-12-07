package io.github.sinamehrad.insureflow.quotation.domain.service;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleInformation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class PremiumCalculator {

    private static final BigDecimal CLAIM_SURCHARGE = new BigDecimal("0.10");

    public BigDecimal calculate(BigDecimal basePremium,
                                VehicleInformation vehicle,
                                int currentYear) {

        Objects.requireNonNull(vehicle);

        if (basePremium == null || basePremium.signum() <= 0) {
            throw new IllegalArgumentException("Base premium must be positive");
        }

        if (vehicle.manufacturingYear() > currentYear) {
            throw new IllegalArgumentException("Manufacturing year cannot be in the future");
        }

        int vehicleAge = currentYear - vehicle.manufacturingYear();

        BigDecimal vehicleMultiplier = calculateVehicleMultiplier(vehicle.vehicleType());

        BigDecimal ageMultiplier = calculateAgeMultiplier(vehicleAge);

        BigDecimal claimsMultiplier = BigDecimal.ONE.add(
                CLAIM_SURCHARGE.multiply(
                        BigDecimal.valueOf(
                                vehicle.previousClaimsCount())));

        BigDecimal discountMultiplier = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(vehicle.noClaimDiscountPercentage())
                        .movePointLeft(2));

        return basePremium
                .multiply(vehicleMultiplier)
                .multiply(ageMultiplier)
                .multiply(claimsMultiplier)
                .multiply(discountMultiplier)
                .setScale(0, RoundingMode.HALF_UP)
                .max(BigDecimal.ONE);
    }

    private BigDecimal calculateVehicleMultiplier(VehicleType vehicleType) {
        return switch (vehicleType) {
            case PASSENGER_CAR -> BigDecimal.ONE;
            case MOTORCYCLE -> new BigDecimal("0.60");
            case TRUCK -> new BigDecimal("1.50");
        };
    }

    private BigDecimal calculateAgeMultiplier(int vehicleAge) {
        if (vehicleAge <= 5) {
            return BigDecimal.ONE;
        }

        if (vehicleAge <= 10) {
            return new BigDecimal("1.10");
        }

        return new BigDecimal("1.20");
    }

}
