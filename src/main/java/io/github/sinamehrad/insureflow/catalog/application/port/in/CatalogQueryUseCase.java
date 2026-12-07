package io.github.sinamehrad.insureflow.catalog.application.port.in;

import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceCompany;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceProduct;

import java.util.List;

public interface CatalogQueryUseCase {

    List<InsuranceCompany> getActiveCompanies();

    List<InsuranceProduct> getAvailableProducts();

}