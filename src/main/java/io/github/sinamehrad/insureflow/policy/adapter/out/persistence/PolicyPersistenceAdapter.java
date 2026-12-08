package io.github.sinamehrad.insureflow.policy.adapter.out.persistence;

import io.github.sinamehrad.insureflow.policy.adapter.out.persistence.mapper.PolicyPersistenceMapper;
import io.github.sinamehrad.insureflow.policy.adapter.out.persistence.repository.SpringDataPolicyRepository;
import io.github.sinamehrad.insureflow.policy.application.exception.PolicyAlreadyIssuedException;
import io.github.sinamehrad.insureflow.policy.application.port.out.PolicyRepository;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class PolicyPersistenceAdapter implements PolicyRepository {

    private final SpringDataPolicyRepository repository;

    public PolicyPersistenceAdapter(SpringDataPolicyRepository repository) {
        this.repository = repository;
    }

    @Override
    public Policy save(Policy policy) {
        var entity = PolicyPersistenceMapper.toEntity(policy);

        try {
            var savedEntity = repository.saveAndFlush(entity);

            return PolicyPersistenceMapper.toDomain(savedEntity);

        } catch (DataIntegrityViolationException exception) {
            Throwable cause = exception;

            while (cause != null) {
                if (cause instanceof ConstraintViolationException violation
                        &&
                        "uk_policies_quotation".equalsIgnoreCase(violation.getConstraintName())) {
                    throw new PolicyAlreadyIssuedException();
                }
                cause = cause.getCause();
            }
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Policy> findByIdAndCustomerId(UUID policyId, UUID customerId) {
        return repository
                .findByIdAndCustomerId(policyId, customerId)
                .map(PolicyPersistenceMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Policy> findAllByCustomerId(UUID customerId) {
        return repository
                .findAllByCustomerIdOrderByIssuedAtDesc(customerId)
                .stream()
                .map(PolicyPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Policy> findByQuotationIdAndCustomerId(UUID quotationId, UUID customerId) {
        return repository
                .findByQuotationIdAndCustomerId(quotationId, customerId)
                .map(PolicyPersistenceMapper::toDomain);
    }

}
