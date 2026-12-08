package io.github.sinamehrad.insureflow.policy.application.service;

import io.github.sinamehrad.insureflow.policy.application.exception.InsuranceOfferNotFoundException;
import io.github.sinamehrad.insureflow.policy.application.exception.PaymentDeclinedException;
import io.github.sinamehrad.insureflow.policy.application.exception.PolicyAlreadyIssuedException;
import io.github.sinamehrad.insureflow.policy.application.exception.QuotationExpiredException;
import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentProcessor;
import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentResult;
import io.github.sinamehrad.insureflow.policy.application.port.out.PolicyRepository;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;
import io.github.sinamehrad.insureflow.policy.domain.service.PolicyNumberGenerator;
import io.github.sinamehrad.insureflow.quotation.application.port.in.GetQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.domain.model.InsuranceOffer;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleInformation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchasePolicyServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-07T16:00:00Z");

    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private final UUID customerId = UUID.randomUUID();
    private final UUID quotationId = UUID.randomUUID();
    private final UUID offerId = UUID.randomUUID();
    private final BigDecimal premium = new BigDecimal("54560000");

    @Mock
    private GetQuotationUseCase getQuotationUseCase;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private PaymentProcessor paymentProcessor;

    private PurchasePolicyService service;

    @BeforeEach
    void setUp() {
        service = new PurchasePolicyService(
                getQuotationUseCase,
                policyRepository,
                paymentProcessor,
                new PolicyNumberGenerator(),
                CLOCK);
    }

    @Test
    void shouldPurchasePolicySuccessfully() {
        Quotation quotation = createQuotation(offerId, NOW.plusSeconds(1800));

        when(getQuotationUseCase.getById(quotationId, customerId))
                .thenReturn(quotation);

        when(policyRepository.findByQuotationIdAndCustomerId(
                quotationId, customerId))
                .thenReturn(Optional.empty());

        when(paymentProcessor.process(quotationId, premium))
                .thenReturn(PaymentResult.APPROVED);

        when(policyRepository.save(any(Policy.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Policy result = service.purchase(
                customerId,
                quotationId,
                offerId);

        assertAll(
                () -> assertEquals(customerId, result.getCustomerId()),
                () -> assertEquals(quotationId, result.getQuotationId()),
                () -> assertEquals(offerId, result.getOfferId()),
                () -> assertEquals(premium, result.getPremium()),
                () -> assertEquals(NOW, result.getIssuedAt()),
                () -> assertEquals("POL-20261207-" +
                                result.getId().toString().replace("-", "")
                                        .toUpperCase(java.util.Locale.ROOT),
                        result.getPolicyNumber())
        );

        verify(paymentProcessor).process(quotationId, premium);
        verify(policyRepository).save(any(Policy.class));
    }

    @Test
    void shouldRejectExpiredQuotation() {
        Quotation quotation = createQuotation(offerId, NOW.minusSeconds(1));

        when(getQuotationUseCase.getById(quotationId, customerId))
                .thenReturn(quotation);

        assertThrows(
                QuotationExpiredException.class,
                () -> service.purchase(customerId, quotationId, offerId)
        );

        verifyNoInteractions(paymentProcessor);
        verify(policyRepository, never()).save(any());
    }

    @Test
    void shouldRejectOfferThatDoesNotBelongToQuotation() {
        Quotation quotation = createQuotation(UUID.randomUUID(), NOW.plusSeconds(1800));

        when(getQuotationUseCase.getById(quotationId, customerId))
                .thenReturn(quotation);

        assertThrows(
                InsuranceOfferNotFoundException.class,
                () -> service.purchase(customerId, quotationId, offerId)
        );

        verifyNoInteractions(paymentProcessor);
        verify(policyRepository, never()).save(any());
    }

    @Test
    void shouldRejectDuplicatePolicyPurchase() {
        Quotation quotation = createQuotation(offerId, NOW.plusSeconds(1800));

        Policy existingPolicy = Policy.issue(
                UUID.randomUUID(),
                "POL-EXISTING",
                customerId,
                quotationId,
                offerId,
                premium,
                NOW,
                NOW.atZone(ZoneOffset.UTC).toLocalDate(),
                NOW.atZone(ZoneOffset.UTC).toLocalDate().plusYears(1)
        );

        when(getQuotationUseCase.getById(quotationId, customerId))
                .thenReturn(quotation);

        when(policyRepository.findByQuotationIdAndCustomerId(
                quotationId, customerId))
                .thenReturn(Optional.of(existingPolicy));

        assertThrows(
                PolicyAlreadyIssuedException.class,
                () -> service.purchase(customerId, quotationId, offerId)
        );

        verifyNoInteractions(paymentProcessor);
        verify(policyRepository, never()).save(any());
    }

    @Test
    void shouldRejectPurchaseWhenPaymentIsDeclined() {
        Quotation quotation = createQuotation(offerId, NOW.plusSeconds(1800));

        when(getQuotationUseCase.getById(quotationId, customerId))
                .thenReturn(quotation);

        when(policyRepository.findByQuotationIdAndCustomerId(
                quotationId, customerId))
                .thenReturn(Optional.empty());

        when(paymentProcessor.process(quotationId, premium))
                .thenReturn(PaymentResult.DECLINED);

        assertThrows(
                PaymentDeclinedException.class,
                () -> service.purchase(customerId, quotationId, offerId)
        );

        verify(policyRepository, never()).save(any());
    }

    private Quotation createQuotation(UUID selectedOfferId, Instant expiresAt) {
        InsuranceOffer offer = new InsuranceOffer(
                selectedOfferId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                premium,
                premium,
                new BigDecimal("500000000"));

        return new Quotation(
                quotationId,
                customerId,
                new VehicleInformation(
                        VehicleType.PASSENGER_CAR,
                        2022,
                        0,
                        0
                ),
                List.of(offer),
                NOW.minusSeconds(60),
                expiresAt
        );
    }

}
