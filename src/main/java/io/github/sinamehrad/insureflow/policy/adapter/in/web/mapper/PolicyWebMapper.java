package io.github.sinamehrad.insureflow.policy.adapter.in.web.mapper;

import io.github.sinamehrad.insureflow.policy.adapter.in.web.dto.response.PolicyResponse;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;

public final class PolicyWebMapper {

    private PolicyWebMapper() {
    }

    public static PolicyResponse toResponse(Policy policy) {
        return new PolicyResponse(
                policy.getId(),
                policy.getPolicyNumber(),
                policy.getQuotationId(),
                policy.getOfferId(),
                policy.getPremium(),
                policy.getStatus(),
                policy.getIssuedAt(),
                policy.getCoverageStart(),
                policy.getCoverageEnd(),
                "IRR"
        );
    }

}
