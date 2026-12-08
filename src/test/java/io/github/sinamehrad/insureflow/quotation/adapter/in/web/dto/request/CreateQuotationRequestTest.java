package io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.request;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateQuotationRequestTest {

    @Test
    void shouldRejectFutureManufacturingYear() {
        int futureYear = Year.now(ZoneOffset.UTC).getValue() + 1;

        var request = new CreateQuotationRequest(
                VehicleType.PASSENGER_CAR,
                futureYear,
                20,
                0
        );

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            var violations = validator.validate(request);

            assertTrue(
                    violations.stream().anyMatch(violation ->
                            violation.getMessage().equals("Manufacturing year cannot be in the future")));
        }
    }

    @Test
    void shouldAcceptCurrentManufacturingYear() {
        int currentYear = Year.now(ZoneOffset.UTC).getValue();

        var request = new CreateQuotationRequest(
                VehicleType.PASSENGER_CAR,
                currentYear,
                20,
                0
        );

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            var violations = validator.validate(request);

            assertTrue(violations.isEmpty());
        }
    }

}
