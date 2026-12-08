package io.github.sinamehrad.insureflow.policy.adapter.out.persistence.repository;

import io.github.sinamehrad.insureflow.policy.adapter.out.persistence.entity.PolicyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPolicyRepository extends JpaRepository<PolicyJpaEntity, UUID> {

    Optional<PolicyJpaEntity> findByIdAndCustomerId(UUID id, UUID customerId);

    List<PolicyJpaEntity> findAllByCustomerIdOrderByIssuedAtDesc(UUID customerId);

    Optional<PolicyJpaEntity> findByQuotationIdAndCustomerId(UUID quotationId, UUID customerId);

}
