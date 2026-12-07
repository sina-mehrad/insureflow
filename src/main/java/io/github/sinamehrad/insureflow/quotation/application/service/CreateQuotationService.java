package io.github.sinamehrad.insureflow.quotation.application.service;

import io.github.sinamehrad.insureflow.catalog.application.port.out.CatalogRepository;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceProduct;
import io.github.sinamehrad.insureflow.quotation.application.exception.NoAvailableInsuranceProductsException;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationCommand;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.application.port.out.QuotationRepository;
import io.github.sinamehrad.insureflow.quotation.domain.model.InsuranceOffer;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleInformation;
import io.github.sinamehrad.insureflow.quotation.domain.service.PremiumCalculator;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.UUID;

public final class CreateQuotationService implements CreateQuotationUseCase {

    private static final Duration QUOTATION_VALIDITY = Duration.ofMinutes(30);

    private final CatalogRepository catalogRepository;
    private final QuotationRepository quotationRepository;
    private final PremiumCalculator premiumCalculator;
    private final Clock clock;

    public CreateQuotationService(CatalogRepository catalogRepository,
                                  QuotationRepository quotationRepository,
                                  PremiumCalculator premiumCalculator,
                                  Clock clock) {
        this.catalogRepository = catalogRepository;
        this.quotationRepository = quotationRepository;
        this.premiumCalculator = premiumCalculator;
        this.clock = clock;
    }

    @Override
    public Quotation create(UUID customerId,
                            CreateQuotationCommand command) {
        VehicleInformation vehicle = new VehicleInformation(
                command.vehicleType(),
                command.manufacturingYear(),
                command.noClaimDiscountPercentage(),
                command.previousClaimsCount()
        );

        int currentYear = Year.now(clock).getValue();

        List<InsuranceProduct> products = catalogRepository.findAllAvailableProducts();

        if (products.isEmpty()) {
            throw new NoAvailableInsuranceProductsException();
        }

        List<InsuranceOffer> offers = products.stream()
                .map(product -> createOffer(product, vehicle, currentYear))
                .toList();

        Instant createdAt = clock.instant();

        Quotation quotation = new Quotation(
                UUID.randomUUID(),
                customerId,
                vehicle,
                offers,
                createdAt,
                createdAt.plus(QUOTATION_VALIDITY));

        return quotationRepository.save(quotation);
    }

    private InsuranceOffer createOffer(InsuranceProduct product,
                                       VehicleInformation vehicle,
                                       int currentYear) {
        return new InsuranceOffer(
                UUID.randomUUID(),
                product.id(),
                product.companyId(),
                product.basePremium(),
                premiumCalculator.calculate(
                        product.basePremium(),
                        vehicle,
                        currentYear
                ),
                product.coverageLimit()
        );
    }

}
