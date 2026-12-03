package io.github.sinamehrad.insureflow.identity.domain.model;

import java.util.Objects;

public record PasswordHash(String value) {

    public PasswordHash {
        Objects.requireNonNull(value, "Password hash cannot be null");

        if (value.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be blank");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[REDACTED]";
    }

}
