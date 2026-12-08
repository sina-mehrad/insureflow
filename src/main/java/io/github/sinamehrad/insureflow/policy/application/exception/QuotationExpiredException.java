package io.github.sinamehrad.insureflow.policy.application.exception;

public class QuotationExpiredException extends RuntimeException {

    public QuotationExpiredException() {
        super("Quotation has expired");
    }

}
