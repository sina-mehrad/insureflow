package io.github.sinamehrad.insureflow.identity.application.model;

import java.time.Instant;
import java.util.Objects;

public record AccessToken(String value,
                          Instant expiresAt) {

    public AccessToken {
        Objects.requireNonNull(value, "Token cannot be null");
        Objects.requireNonNull(expiresAt, "Expiration cannot be null");

        if (value.isBlank()) {
            throw new IllegalArgumentException("Token cannot be blank");
        }
    }

    @Override
    public String toString() {
        return "AccessToken[REDACTED]";
    }

}
