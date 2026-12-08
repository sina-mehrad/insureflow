package io.github.sinamehrad.insureflow.policy.application.exception;

public class InsuranceOfferNotFoundException extends RuntimeException {

    public InsuranceOfferNotFoundException() {
        super("Insurance offer does not belong to this quotation");
    }

}
