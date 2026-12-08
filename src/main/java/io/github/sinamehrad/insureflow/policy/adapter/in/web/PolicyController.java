package io.github.sinamehrad.insureflow.policy.adapter.in.web;

import io.github.sinamehrad.insureflow.policy.adapter.in.web.dto.response.PolicyResponse;
import io.github.sinamehrad.insureflow.policy.adapter.in.web.mapper.PolicyWebMapper;
import io.github.sinamehrad.insureflow.policy.application.port.in.GetPolicyUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/policies")
@Tag(name = "Insurance Policies")
@SecurityRequirement(name = "bearerAuth")
public class PolicyController {

    private final GetPolicyUseCase getPolicyUseCase;

    public PolicyController(GetPolicyUseCase getPolicyUseCase) {
        this.getPolicyUseCase = getPolicyUseCase;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve an issued policy")
    public ResponseEntity<PolicyResponse> getPolicy(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        UUID customerId = UUID.fromString(jwt.getSubject());

        var policy = getPolicyUseCase.getById(id, customerId);

        return ResponseEntity.ok(PolicyWebMapper.toResponse(policy));
    }

    @GetMapping
    @Operation(summary = "Retrieve customer policy history")
    public ResponseEntity<List<PolicyResponse>> getPolicies(@AuthenticationPrincipal Jwt jwt) {
        UUID customerId = UUID.fromString(jwt.getSubject());

        var policies = getPolicyUseCase
                .getAllForCustomer(customerId)
                .stream()
                .map(PolicyWebMapper::toResponse)
                .toList();

        return ResponseEntity.ok(policies);
    }

}
