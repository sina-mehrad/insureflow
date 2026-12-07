package io.github.sinamehrad.insureflow.catalog.adapter.in.web;

import io.github.sinamehrad.insureflow.catalog.adapter.in.web.dto.response.InsuranceCompanyResponse;
import io.github.sinamehrad.insureflow.catalog.adapter.in.web.dto.response.InsuranceProductResponse;
import io.github.sinamehrad.insureflow.catalog.application.port.in.CatalogQueryUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog")
@Tag(
        name = "Insurance Catalog",
        description = "Browse available insurance companies and products"
)
@SecurityRequirement(name = "bearerAuth")
public class CatalogController {

    private final CatalogQueryUseCase catalogQueryUseCase;

    public CatalogController(CatalogQueryUseCase catalogQueryUseCase) {
        this.catalogQueryUseCase = catalogQueryUseCase;
    }

    @GetMapping("/companies")
    @Operation(summary = "Retrieve all active insurance companies")
    public List<InsuranceCompanyResponse> getCompanies() {
        return catalogQueryUseCase.getActiveCompanies()
                .stream()
                .map(company -> new InsuranceCompanyResponse(
                        company.id(),
                        company.code(),
                        company.name()
                ))
                .toList();
    }

    @GetMapping("/products")
    @Operation(summary = "Retrieve all available insurance products")
    public List<InsuranceProductResponse> getProducts() {
        return catalogQueryUseCase.getAvailableProducts()
                .stream()
                .map(product -> new InsuranceProductResponse(
                        product.id(),
                        product.companyId(),
                        product.code(),
                        product.name(),
                        product.basePremium(),
                        product.coverageLimit(),
                        "IRR"
                ))
                .toList();
    }

}
