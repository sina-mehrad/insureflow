package io.github.sinamehrad.insureflow.catalog.domain.model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record InsuranceCompany(UUID id,
                               String code,
                               String name,
                               boolean active) {

    public InsuranceCompany {
        Objects.requireNonNull(id, "Company ID cannot be null");

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Company code cannot be blank");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Company name cannot be blank");
        }

        code = code.strip().toUpperCase(Locale.ROOT);
        name = name.strip();
    }

}
