package io.github.sinamehrad.insureflow.identity.domain.model;

import io.github.sinamehrad.insureflow.identity.domain.exception.InvalidEmailAddressException;

import java.util.Locale;

public record EmailAddress(String value) {

    private static final int MAX_LENGTH = 254;

    public EmailAddress {
        if (value == null) {
            throw new InvalidEmailAddressException();
        }

        value = value.strip().toLowerCase(Locale.ROOT);

        if (value.isBlank()) {
            throw new InvalidEmailAddressException();
        }

        if (value.length() > MAX_LENGTH) {
            throw new InvalidEmailAddressException();
        }

        if (value.chars().anyMatch(Character::isWhitespace)) {
            throw new InvalidEmailAddressException();
        }

        int atIndex = value.indexOf('@');

        if (atIndex <= 0 || atIndex != value.lastIndexOf('@') || atIndex == value.length() - 1) {
            throw new InvalidEmailAddressException();
        }
    }

}
