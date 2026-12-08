package io.github.sinamehrad.insureflow.policy.application.service;

import io.github.sinamehrad.insureflow.policy.application.exception.InsuranceOfferNotFoundException;
import io.github.sinamehrad.insureflow.policy.application.exception.PaymentDeclinedException;
import io.github.sinamehrad.insureflow.policy.application.exception.PolicyAlreadyIssuedException;
import io.github.sinamehrad.insureflow.policy.application.exception.QuotationExpiredException;
import io.github.sinamehrad.insureflow.policy.application.port.in.PurchasePolicyUseCase;
import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentProcessor;
import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentResult;
import io.github.sinamehrad.insureflow.policy.application.port.out.PolicyRepository;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;
import io.github.sinamehrad.insureflow.policy.domain.service.PolicyNumberGenerator;
import io.github.sinamehrad.insureflow.quotation.application.port.in.GetQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.domain.model.InsuranceOffer;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class PurchasePolicyService implements PurchasePolicyUseCase {

    private final GetQuotationUseCase getQuotationUseCase;
    private final PolicyRepository policyRepository;
    private final PaymentProcessor paymentProcessor;
    private final PolicyNumberGenerator policyNumberGenerator;
    private final Clock clock;

    public PurchasePolicyService(GetQuotationUseCase getQuotationUseCase,
                                 PolicyRepository policyRepository,
                                 PaymentProcessor paymentProcessor,
                                 PolicyNumberGenerator policyNumberGenerator,
                                 Clock clock) {
        this.getQuotationUseCase = getQuotationUseCase;
        this.policyRepository = policyRepository;
        this.paymentProcessor = paymentProcessor;
        this.policyNumberGenerator = policyNumberGenerator;
        this.clock = clock;
    }

    @Override
    public Policy purchase(UUID customerId, UUID quotationId, UUID offerId) {
        Quotation quotation = getQuotationUseCase.getById(quotationId, customerId);

        if (quotation.isExpired(clock.instant())) {
            throw new QuotationExpiredException();
        }

        InsuranceOffer offer = quotation.offers()
                .stream()
                .filter(item -> item.id().equals(offerId))
                .findFirst()
                .orElseThrow(InsuranceOfferNotFoundException::new);

        if (policyRepository.findByQuotationIdAndCustomerId(quotationId, customerId).isPresent()) {
            throw new PolicyAlreadyIssuedException();
        }

        PaymentResult paymentResult = paymentProcessor.process(quotationId, offer.finalPremium());

        if (paymentResult != PaymentResult.APPROVED) {
            throw new PaymentDeclinedException();
        }

        UUID policyId = UUID.randomUUID();

        Instant issuedAt = clock.instant();

        LocalDate coverageStart = issuedAt
                .atZone(clock.getZone())
                .toLocalDate();

        LocalDate coverageEnd = coverageStart.plusYears(1);

        String policyNumber = policyNumberGenerator.generate(policyId, issuedAt);

        Policy policy = Policy.issue(
                policyId,
                policyNumber,
                customerId,
                quotationId,
                offerId,
                offer.finalPremium(),
                issuedAt,
                coverageStart,
                coverageEnd
        );

        return policyRepository.save(policy);
    }

}
