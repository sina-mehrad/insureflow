package io.github.sinamehrad.insureflow.policy.adapter.out.payment;

import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimulatedPaymentProcessorTest {

    private final SimulatedPaymentProcessor processor = new SimulatedPaymentProcessor();

    @Test
    void shouldApprovePositivePayment() {
        PaymentResult result = processor.process(UUID.randomUUID(), new BigDecimal("54560000"));

        assertEquals(PaymentResult.APPROVED, result);
    }

    @Test
    void shouldRejectZeroPaymentAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> processor.process(
                        UUID.randomUUID(),
                        BigDecimal.ZERO
                )
        );
    }

}
