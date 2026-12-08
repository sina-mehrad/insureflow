package io.github.sinamehrad.insureflow.policy.adapter.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PurchasePolicyRequest(@NotNull UUID offerId) {
}
