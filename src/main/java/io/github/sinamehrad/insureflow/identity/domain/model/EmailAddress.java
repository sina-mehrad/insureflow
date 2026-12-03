package io.github.sinamehrad.insureflow.identity.domain.model;

import java.util.Locale;
import java.util.Objects;

public record EmailAddress(String value) {

    private static final int MAX_LENGTH = 254;

    public EmailAddress {
        Objects.requireNonNull(value, "Email cannot be null");

        value = value.strip().toLowerCase(Locale.ROOT);

        if (value.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Email is too long");
        }

        if (value.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Email cannot contain whitespace");
        }

        int atIndex = value.indexOf('@');

        if (atIndex <= 0
                || atIndex != value.lastIndexOf('@')
                || atIndex == value.length() - 1) {
            throw new IllegalArgumentException("Invalid email address");
        }
    }

}
