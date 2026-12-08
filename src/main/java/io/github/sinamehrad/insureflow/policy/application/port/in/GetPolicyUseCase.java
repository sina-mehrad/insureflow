package io.github.sinamehrad.insureflow.policy.application.port.in;

import io.github.sinamehrad.insureflow.policy.domain.model.Policy;

import java.util.List;
import java.util.UUID;

public interface GetPolicyUseCase {

    Policy getById(UUID policyId, UUID customerId);

    List<Policy> getAllForCustomer(UUID customerId);

}
