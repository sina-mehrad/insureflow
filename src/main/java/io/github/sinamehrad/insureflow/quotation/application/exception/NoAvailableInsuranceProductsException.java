package io.github.sinamehrad.insureflow.quotation.application.exception;

public class NoAvailableInsuranceProductsException extends RuntimeException {

    public NoAvailableInsuranceProductsException() {
        super("No insurance products are currently available");
    }

}
