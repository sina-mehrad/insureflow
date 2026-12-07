package io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.repository;

import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.entity.InsuranceProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SpringDataInsuranceProductRepository extends JpaRepository<InsuranceProductJpaEntity, UUID> {

    @Query("""
            SELECT p
            FROM InsuranceProductJpaEntity p
            WHERE p.active = true
            AND EXISTS (
                SELECT c.id
                FROM InsuranceCompanyJpaEntity c
                WHERE c.id = p.companyId
                AND c.active = true
            )
            ORDER BY p.basePremium ASC, p.id ASC
            """)
    List<InsuranceProductJpaEntity> findAllAvailableProducts();
}
