package io.github.sinamehrad.insureflow.catalog.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record InsuranceProductResponse(UUID id,
                                       UUID companyId,
                                       String code,
                                       String name,
                                       BigDecimal basePremium,
                                       BigDecimal coverageLimit,
                                       String currency) {
}
