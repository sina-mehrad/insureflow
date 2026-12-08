package io.github.sinamehrad.insureflow.policy.adapter.in.web;

import io.github.sinamehrad.insureflow.policy.adapter.in.web.dto.request.PurchasePolicyRequest;
import io.github.sinamehrad.insureflow.policy.adapter.in.web.dto.response.PolicyResponse;
import io.github.sinamehrad.insureflow.policy.adapter.in.web.mapper.PolicyWebMapper;
import io.github.sinamehrad.insureflow.policy.application.port.in.PurchasePolicyUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@Tag(name = "Insurance Policies")
@SecurityRequirement(name = "bearerAuth")
public class PolicyPurchaseController {

    private final PurchasePolicyUseCase purchasePolicyUseCase;

    public PolicyPurchaseController(PurchasePolicyUseCase purchasePolicyUseCase) {
        this.purchasePolicyUseCase = purchasePolicyUseCase;
    }

    @PostMapping("/api/v1/quotations/{quotationId}/purchase")
    @Operation(summary = "Purchase an insurance offer")
    public ResponseEntity<PolicyResponse> purchase(@AuthenticationPrincipal Jwt jwt,
                                                   @PathVariable UUID quotationId,
                                                   @Valid @RequestBody PurchasePolicyRequest request) {

        UUID customerId = UUID.fromString(jwt.getSubject());
        var policy = purchasePolicyUseCase.purchase(
                customerId,
                quotationId,
                request.offerId());

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/policies/{id}")
                .buildAndExpand(policy.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(PolicyWebMapper.toResponse(policy));
    }

}
