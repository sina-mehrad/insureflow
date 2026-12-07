package io.github.sinamehrad.insureflow.catalog.adapter.out.persistence;

import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.mapper.InsuranceCompanyPersistenceMapper;
import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.mapper.InsuranceProductPersistenceMapper;
import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.repository.SpringDataInsuranceCompanyRepository;
import io.github.sinamehrad.insureflow.catalog.adapter.out.persistence.repository.SpringDataInsuranceProductRepository;
import io.github.sinamehrad.insureflow.catalog.application.port.out.CatalogRepository;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceCompany;
import io.github.sinamehrad.insureflow.catalog.domain.model.InsuranceProduct;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CatalogPersistenceAdapter implements CatalogRepository {

    private final SpringDataInsuranceCompanyRepository companyRepository;
    private final SpringDataInsuranceProductRepository productRepository;

    public CatalogPersistenceAdapter(SpringDataInsuranceCompanyRepository companyRepository,
                                     SpringDataInsuranceProductRepository productRepository) {
        this.companyRepository = companyRepository;
        this.productRepository = productRepository;
    }

    @Override
    public List<InsuranceCompany> findAllActiveCompanies() {
        return companyRepository
                .findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(InsuranceCompanyPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<InsuranceProduct> findAllAvailableProducts() {
        return productRepository
                .findAllAvailableProducts()
                .stream()
                .map(InsuranceProductPersistenceMapper::toDomain)
                .toList();
    }

}
