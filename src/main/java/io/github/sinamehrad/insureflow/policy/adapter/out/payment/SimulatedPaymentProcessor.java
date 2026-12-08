package io.github.sinamehrad.insureflow.policy.adapter.out.payment;

import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentProcessor;
import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Component
public final class SimulatedPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(UUID quotationId, BigDecimal amount) {
        Objects.requireNonNull(quotationId, "Quotation ID cannot be null");
        Objects.requireNonNull(amount, "Payment amount cannot be null");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }

        // MVP: simulate a successful payment.
        return PaymentResult.APPROVED;
    }

}
