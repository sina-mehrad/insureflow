package io.github.sinamehrad.insureflow.policy.domain.service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class PolicyNumberGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

    public String generate(UUID policyId, Instant issuedAt) {
        Objects.requireNonNull(policyId, "Policy ID cannot be null");
        Objects.requireNonNull(issuedAt, "Issued time cannot be null");

        String date = issuedAt
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
                .format(DATE_FORMATTER);

        String identifier = policyId.toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        return "POL-" + date + "-" + identifier;
    }

}
