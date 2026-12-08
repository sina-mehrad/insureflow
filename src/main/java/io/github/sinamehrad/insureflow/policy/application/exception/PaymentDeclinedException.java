package io.github.sinamehrad.insureflow.policy.application.exception;

public class PaymentDeclinedException extends RuntimeException {

    public PaymentDeclinedException() {
        super("Payment was declined");
    }

}
