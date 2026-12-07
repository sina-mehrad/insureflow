package io.github.sinamehrad.insureflow.catalog.application.service;

import io.github.sinamehrad.insureflow.catalog.application.port.in.CatalogQueryUseCase;
import io.github.sinamehrad.insureflow.catalog.application.port.out.CatalogRepository;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceCompany;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceProduct;

import java.util.List;

public final class CatalogQueryService implements CatalogQueryUseCase {

    private final CatalogRepository catalogRepository;

    public CatalogQueryService(CatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    @Override
    public List<InsuranceCompany> getActiveCompanies() {
        return catalogRepository.findAllActiveCompanies();
    }

    @Override
    public List<InsuranceProduct> getAvailableProducts() {
        return catalogRepository.findAllAvailableProducts();
    }

}