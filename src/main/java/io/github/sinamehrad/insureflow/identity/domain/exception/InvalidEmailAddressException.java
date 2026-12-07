package io.github.sinamehrad.insureflow.identity.domain.exception;

public final class InvalidEmailAddressException extends RuntimeException {

    public InvalidEmailAddressException() {
        super("Invalid email address");
    }

}
