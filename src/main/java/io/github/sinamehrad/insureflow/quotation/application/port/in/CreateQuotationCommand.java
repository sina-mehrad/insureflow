package io.github.sinamehrad.insureflow.quotation.application.port.in;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;

public record CreateQuotationCommand(VehicleType vehicleType,
                                     int manufacturingYear,
                                     int noClaimDiscountPercentage,
                                     int previousClaimsCount) {
}
