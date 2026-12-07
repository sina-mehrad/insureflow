package io.github.sinamehrad.insureflow.quotation.application.service;

import io.github.sinamehrad.insureflow.quotation.application.exception.QuotationNotFoundException;
import io.github.sinamehrad.insureflow.quotation.application.port.in.GetQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.application.port.out.QuotationRepository;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;

import java.util.List;
import java.util.UUID;

public final class GetQuotationService implements GetQuotationUseCase {

    private final QuotationRepository quotationRepository;

    public GetQuotationService(QuotationRepository quotationRepository) {
        this.quotationRepository = quotationRepository;
    }

    @Override
    public Quotation getById(UUID quotationId,
                             UUID customerId) {
        return quotationRepository
                .findByIdAndCustomerId(quotationId, customerId)
                .orElseThrow(QuotationNotFoundException::new);
    }

    @Override
    public List<Quotation> getAllForCustomer(UUID customerId) {
        return quotationRepository.findAllByCustomerId(customerId);
    }

}
