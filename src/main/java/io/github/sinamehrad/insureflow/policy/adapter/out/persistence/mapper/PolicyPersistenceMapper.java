package io.github.sinamehrad.insureflow.policy.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.policy.adapter.out.persistence.entity.PolicyJpaEntity;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;

public final class PolicyPersistenceMapper {

    private PolicyPersistenceMapper() {
    }

    public static PolicyJpaEntity toEntity(Policy policy) {
        return new PolicyJpaEntity(
                policy.getId(),
                policy.getPolicyNumber(),
                policy.getCustomerId(),
                policy.getQuotationId(),
                policy.getOfferId(),
                policy.getPremium(),
                policy.getStatus(),
                policy.getIssuedAt(),
                policy.getCoverageStart(),
                policy.getCoverageEnd()
        );
    }

    public static Policy toDomain(PolicyJpaEntity entity) {
        return Policy.reconstitute(
                entity.getId(),
                entity.getPolicyNumber(),
                entity.getCustomerId(),
                entity.getQuotationId(),
                entity.getOfferId(),
                entity.getPremium(),
                entity.getStatus(),
                entity.getIssuedAt(),
                entity.getCoverageStart(),
                entity.getCoverageEnd()
        );
    }

}
