package io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.repository;

import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.entity.InsuranceCompanyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataInsuranceCompanyRepository extends JpaRepository<InsuranceCompanyJpaEntity, UUID> {

    List<InsuranceCompanyJpaEntity> findAllByActiveTrueOrderByNameAsc();
}
