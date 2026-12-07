package io.github.sinamehrad.insureflow.catalog.adapter.in.web.dto.response;

import java.util.UUID;

public record InsuranceCompanyResponse(UUID id,
                                       String code,
                                       String name) {

}
