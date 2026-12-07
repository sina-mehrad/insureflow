package io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record QuotationResponse(UUID id,
                                VehicleInformationResponse vehicle,
                                List<InsuranceOfferResponse> offers,
                                Instant createdAt,
                                Instant expiresAt) {
}
