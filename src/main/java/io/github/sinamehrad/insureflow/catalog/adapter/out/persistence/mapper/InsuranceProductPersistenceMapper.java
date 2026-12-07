package io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.entity.InsuranceProductJpaEntity;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceProduct;

public final class InsuranceProductPersistenceMapper {

    private InsuranceProductPersistenceMapper() {
    }

    public static InsuranceProduct toDomain(InsuranceProductJpaEntity entity) {
        return new InsuranceProduct(
                entity.getId(),
                entity.getCompanyId(),
                entity.getCode(),
                entity.getName(),
                entity.getBasePremium(),
                entity.getCoverageLimit(),
                entity.isActive()
        );
    }

}
