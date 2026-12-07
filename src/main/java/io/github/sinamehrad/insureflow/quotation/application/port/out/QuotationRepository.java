package io.github.sinamehrad.insureflow.quotation.application.port.out;

import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuotationRepository {

    Quotation save(Quotation quotation);

    Optional<Quotation> findByIdAndCustomerId(UUID quotationId, UUID customerId);

    List<Quotation> findAllByCustomerId(UUID customerId);

}
