package io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.repository;

import io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.entity.QuotationJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataQuotationRepository extends JpaRepository<QuotationJpaEntity, UUID> {

    @EntityGraph(attributePaths = "offers")
    Optional<QuotationJpaEntity> findByIdAndCustomerId(UUID id, UUID customerId);

    @EntityGraph(attributePaths = "offers")
    List<QuotationJpaEntity> findAllByCustomerIdOrderByCreatedAtDesc(UUID customerId);

}
