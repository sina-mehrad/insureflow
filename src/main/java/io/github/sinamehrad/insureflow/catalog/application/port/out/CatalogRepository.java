package io.github.sinamehrad.insureflow.catalog.application.port.out;

import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceCompany;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceProduct;

import java.util.List;

public interface CatalogRepository {

    List<InsuranceCompany> findAllActiveCompanies();

    List<InsuranceProduct> findAllAvailableProducts();

}
