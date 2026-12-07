package io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response;

import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;

public record VehicleInformationResponse(VehicleType vehicleType,
                                         int manufacturingYear,
                                         int noClaimDiscountPercentage,
                                         int previousClaimsCount) {
}
