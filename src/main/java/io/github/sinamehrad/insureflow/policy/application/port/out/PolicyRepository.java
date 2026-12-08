package io.github.sinamehrad.insureflow.policy.application.port.out;

import io.github.sinamehrad.insureflow.policy.domain.model.Policy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolicyRepository {

    Policy save(Policy policy);

    Optional<Policy> findByIdAndCustomerId(UUID policyId, UUID customerId);

    List<Policy> findAllByCustomerId(UUID customerId);

    Optional<Policy> findByQuotationIdAndCustomerId(UUID quotationId, UUID customerId);

}
