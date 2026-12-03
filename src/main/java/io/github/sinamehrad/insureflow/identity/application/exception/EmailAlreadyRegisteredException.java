package io.github.sinamehrad.insureflow.identity.application.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException() {
        super("Email address is already registered");
    }

}
