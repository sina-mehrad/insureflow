package io.github.sinamehrad.insureflow.quotation.application.exception;

public class QuotationNotFoundException extends RuntimeException {

    public QuotationNotFoundException() {
        super("Quotation not found");
    }
}
