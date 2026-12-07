package io.github.sinamehrad.insureflow.quotation.application.port.in;

import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;

import java.util.List;
import java.util.UUID;

public interface GetQuotationUseCase {

    Quotation getById(UUID quotationId, UUID customerId);

    List<Quotation> getAllForCustomer(UUID customerId);

}