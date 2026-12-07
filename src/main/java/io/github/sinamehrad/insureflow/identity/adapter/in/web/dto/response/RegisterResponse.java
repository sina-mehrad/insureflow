package io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.response;

import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;

import java.time.Instant;
import java.util.UUID;

public record RegisterResponse(UUID userId,
                               String email,
                               UserRole role,
                               Instant createdAt) {
}
