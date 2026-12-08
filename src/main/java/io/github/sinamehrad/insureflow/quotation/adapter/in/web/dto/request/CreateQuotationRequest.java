package io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.request;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Year;
import java.time.ZoneOffset;

public record CreateQuotationRequest(@NotNull
                                     VehicleType vehicleType,

                                     @Min(1900)
                                     @Max(9999)
                                     int manufacturingYear,

                                     @Min(0)
                                     @Max(70)
                                     int noClaimDiscountPercentage,

                                     @Min(0)
                                     int previousClaimsCount) {

    @AssertTrue(message = "Manufacturing year cannot be in the future")
    public boolean isManufacturingYearNotInFuture() {
        return manufacturingYear <= Year.now(ZoneOffset.UTC).getValue();
    }

}
