package io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record InsuranceOfferResponse(UUID id,
                                     UUID productId,
                                     UUID companyId,
                                     BigDecimal basePremium,
                                     BigDecimal finalPremium,
                                     BigDecimal coverageLimit,
                                     String currency) {
}
