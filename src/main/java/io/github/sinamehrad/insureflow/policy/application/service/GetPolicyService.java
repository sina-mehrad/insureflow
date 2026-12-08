package io.github.sinamehrad.insureflow.policy.application.service;

import io.github.sinamehrad.insureflow.policy.application.exception.PolicyNotFoundException;
import io.github.sinamehrad.insureflow.policy.application.port.in.GetPolicyUseCase;
import io.github.sinamehrad.insureflow.policy.application.port.out.PolicyRepository;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;

import java.util.List;
import java.util.UUID;

public final class GetPolicyService implements GetPolicyUseCase {

    private final PolicyRepository policyRepository;

    public GetPolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Override
    public Policy getById(UUID policyId, UUID customerId) {
        return policyRepository
                .findByIdAndCustomerId(policyId, customerId)
                .orElseThrow(PolicyNotFoundException::new);
    }

    @Override
    public List<Policy> getAllForCustomer(UUID customerId) {
        return policyRepository.findAllByCustomerId(customerId);
    }
}
