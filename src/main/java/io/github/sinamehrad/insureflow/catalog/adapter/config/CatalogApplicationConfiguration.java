package io.github.sinamehrad.insureflow.catalog.adapter.config;

import io.github.sinamehrad.insureflow.catalog.application.port.in.CatalogQueryUseCase;
import io.github.sinamehrad.insureflow.catalog.application.port.out.CatalogRepository;
import io.github.sinamehrad.insureflow.catalog.application.service.CatalogQueryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class CatalogApplicationConfiguration {

    @Bean
    public CatalogQueryUseCase catalogQueryUseCase(CatalogRepository catalogRepository) {
        return new CatalogQueryService(catalogRepository);
    }

}
