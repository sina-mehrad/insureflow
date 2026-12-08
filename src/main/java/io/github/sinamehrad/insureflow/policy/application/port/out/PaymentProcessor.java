package io.github.sinamehrad.insureflow.policy.application.port.out;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentProcessor {

    PaymentResult process(UUID quotationId, BigDecimal amount);

}
