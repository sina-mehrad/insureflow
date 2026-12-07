package io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.response;

import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;

import java.time.Instant;
import java.util.UUID;

public record AuthenticationResponse(UUID userId,
                                     String email,
                                     UserRole role,
                                     String accessToken,
                                     Instant expiresAt) {

    @Override
    public String toString() {
        return "AuthenticationResponse[userId=" + userId
                + ", email=" + email
                + ", role=" + role
                + ", accessToken=REDACTED"
                + ", expiresAt=" + expiresAt + "]";
    }

}
