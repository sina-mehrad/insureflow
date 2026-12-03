package io.github.sinamehrad.insureflow.identity.application.port.in;

import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;

import java.time.Instant;

public record RegisterUserResult(UserId userId,
                                 EmailAddress email,
                                 UserRole role,
                                 Instant createdAt) {
}
