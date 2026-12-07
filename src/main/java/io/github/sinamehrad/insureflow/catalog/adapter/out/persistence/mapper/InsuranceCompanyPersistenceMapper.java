package io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.entity.InsuranceCompanyJpaEntity;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceCompany;

public final class InsuranceCompanyPersistenceMapper {

    private InsuranceCompanyPersistenceMapper() {
    }

    public static InsuranceCompany toDomain(InsuranceCompanyJpaEntity entity) {
        return new InsuranceCompany(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.isActive()
        );
    }

}
