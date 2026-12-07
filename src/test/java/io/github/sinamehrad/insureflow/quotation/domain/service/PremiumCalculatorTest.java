package io.github.sinamehrad.insureflow.quotation.domain.service;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleInformation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PremiumCalculatorTest {

    private final PremiumCalculator calculator = new PremiumCalculator();

    @Test
    void shouldCalculatePremiumForPassengerCar() {
        VehicleInformation vehicle = new VehicleInformation(
                VehicleType.PASSENGER_CAR,
                2020,
                20,
                0);

        BigDecimal result = calculator.calculate(
                new BigDecimal("62000000"),
                vehicle,
                2026);

        assertEquals(new BigDecimal("54560000"), result);
    }

}
