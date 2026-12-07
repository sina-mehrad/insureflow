package io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.entity.InsuranceOfferJpaEntity;
import io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.entity.QuotationJpaEntity;
import io.github.sinamehrad.insureflow.quotation.domain.model.InsuranceOffer;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleInformation;

import java.util.List;

public final class QuotationPersistenceMapper {

    private QuotationPersistenceMapper() {
    }

    public static QuotationJpaEntity toEntity(Quotation quotation) {
        QuotationJpaEntity entity = new QuotationJpaEntity(
                quotation.id(),
                quotation.customerId(),
                quotation.vehicle().vehicleType(),
                quotation.vehicle().manufacturingYear(),
                quotation.vehicle().noClaimDiscountPercentage(),
                quotation.vehicle().previousClaimsCount(),
                quotation.createdAt(),
                quotation.expiresAt()
        );

        quotation.offers()
                .stream()
                .map(QuotationPersistenceMapper::toEntity)
                .forEach(entity::addOffer);

        return entity;
    }

    public static Quotation toDomain(QuotationJpaEntity entity) {
        VehicleInformation vehicle = new VehicleInformation(
                entity.getVehicleType(),
                entity.getManufacturingYear(),
                entity.getNoClaimDiscountPercentage(),
                entity.getPreviousClaimsCount()
        );

        List<InsuranceOffer> offers = entity.getOffers()
                .stream()
                .map(QuotationPersistenceMapper::toDomain)
                .toList();

        return new Quotation(
                entity.getId(),
                entity.getCustomerId(),
                vehicle,
                offers,
                entity.getCreatedAt(),
                entity.getExpiresAt()
        );
    }

    private static InsuranceOfferJpaEntity toEntity(InsuranceOffer offer) {
        return new InsuranceOfferJpaEntity(
                offer.id(),
                offer.productId(),
                offer.companyId(),
                offer.basePremium(),
                offer.finalPremium(),
                offer.coverageLimit()
        );
    }

    private static InsuranceOffer toDomain(InsuranceOfferJpaEntity entity) {
        return new InsuranceOffer(
                entity.getId(),
                entity.getProductId(),
                entity.getCompanyId(),
                entity.getBasePremium(),
                entity.getFinalPremium(),
                entity.getCoverageLimit()
        );
    }

}
