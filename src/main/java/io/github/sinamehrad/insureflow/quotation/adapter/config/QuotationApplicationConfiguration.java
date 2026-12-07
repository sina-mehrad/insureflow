package io.github.sinamehrad.insureflow.quotation.adapter.config;

import io.github.sinamehrad.insureflow.catalog.application.port.out.CatalogRepository;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.application.port.in.GetQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.application.port.out.QuotationRepository;
import io.github.sinamehrad.insureflow.quotation.application.service.CreateQuotationService;
import io.github.sinamehrad.insureflow.quotation.application.service.GetQuotationService;
import io.github.sinamehrad.insureflow.quotation.domain.service.PremiumCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
public class QuotationApplicationConfiguration {

    @Bean
    public PremiumCalculator premiumCalculator() {
        return new PremiumCalculator();
    }

    @Bean
    public CreateQuotationUseCase createQuotationUseCase(CatalogRepository catalogRepository,
                                                         QuotationRepository quotationRepository,
                                                         PremiumCalculator premiumCalculator,
                                                         Clock clock) {
        return new CreateQuotationService(
                catalogRepository,
                quotationRepository,
                premiumCalculator,
                clock
        );
    }

    @Bean
    public GetQuotationUseCase getQuotationUseCase(QuotationRepository quotationRepository) {
        return new GetQuotationService(quotationRepository);
    }

}
