package io.github.sinamehrad.insureflow.policy.application.exception;

public class PolicyAlreadyIssuedException extends RuntimeException {

    public PolicyAlreadyIssuedException() {
        super("A policy has already been issued for this quotation");
    }

}
