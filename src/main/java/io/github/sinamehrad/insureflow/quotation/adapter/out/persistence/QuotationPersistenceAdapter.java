package io.github.sinamehrad.insureflow.quotation.adapter.out.persistence;

import io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.mapper.QuotationPersistenceMapper;
import io.github.sinamehrad.insureflow.quotation.adapter.out.persistence.repository.SpringDataQuotationRepository;
import io.github.sinamehrad.insureflow.quotation.application.port.out.QuotationRepository;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class QuotationPersistenceAdapter implements QuotationRepository {

    private final SpringDataQuotationRepository repository;

    public QuotationPersistenceAdapter(SpringDataQuotationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Quotation save(Quotation quotation) {
        var entity = QuotationPersistenceMapper.toEntity(quotation);

        var savedEntity = repository.saveAndFlush(entity);

        return QuotationPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Quotation> findByIdAndCustomerId(UUID quotationId,
                                                     UUID customerId) {
        return repository.findByIdAndCustomerId(quotationId, customerId)
                .map(QuotationPersistenceMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Quotation> findAllByCustomerId(UUID customerId) {
        return repository
                .findAllByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(QuotationPersistenceMapper::toDomain)
                .toList();
    }

}

