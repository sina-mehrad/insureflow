package io.github.sinamehrad.insureflow.quotation.application.port.in;

import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;

import java.util.UUID;

public interface CreateQuotationUseCase {

    Quotation create(UUID customerId, CreateQuotationCommand command);

}