package io.github.sinamehrad.insureflow.quotation.adapter.in.web.mapper;

import io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.request.CreateQuotationRequest;
import io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response.InsuranceOfferResponse;
import io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response.QuotationResponse;
import io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response.VehicleInformationResponse;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationCommand;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;

public final class QuotationWebMapper {

    private QuotationWebMapper() {
    }

    public static CreateQuotationCommand toCommand(CreateQuotationRequest request) {
        return new CreateQuotationCommand(
                request.vehicleType(),
                request.manufacturingYear(),
                request.noClaimDiscountPercentage(),
                request.previousClaimsCount()
        );
    }

    public static QuotationResponse toResponse(Quotation quotation) {
        var vehicle = new VehicleInformationResponse(
                quotation.vehicle().vehicleType(),
                quotation.vehicle().manufacturingYear(),
                quotation.vehicle().noClaimDiscountPercentage(),
                quotation.vehicle().previousClaimsCount()
        );

        var offers = quotation.offers()
                .stream()
                .map(offer -> new InsuranceOfferResponse(
                        offer.id(),
                        offer.productId(),
                        offer.companyId(),
                        offer.basePremium(),
                        offer.finalPremium(),
                        offer.coverageLimit(),
                        "IRR"
                ))
                .toList();

        return new QuotationResponse(
                quotation.id(),
                vehicle,
                offers,
                quotation.createdAt(),
                quotation.expiresAt()
        );
    }

}
