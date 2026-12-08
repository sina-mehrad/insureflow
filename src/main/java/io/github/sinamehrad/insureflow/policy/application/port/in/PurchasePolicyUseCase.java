package io.github.sinamehrad.insureflow.policy.application.port.in;

import io.github.sinamehrad.insureflow.policy.domain.model.Policy;

import java.util.UUID;

public interface PurchasePolicyUseCase {

    Policy purchase(UUID customerId, UUID quotationId, UUID offerId);
}
