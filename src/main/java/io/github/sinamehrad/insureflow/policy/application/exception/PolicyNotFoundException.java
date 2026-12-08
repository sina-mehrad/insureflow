package io.github.sinamehrad.insureflow.policy.application.exception;

public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException() {
        super("Policy not found");
    }

}
