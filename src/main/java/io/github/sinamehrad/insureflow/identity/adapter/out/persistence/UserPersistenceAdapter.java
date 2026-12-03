package io.github.sinamehrad.insureflow.identity.adapter.out.persistence;

import io.github.sinamehrad.insureflow.identity.adapter.out.persistence.mapper.UserPersistenceMapper;
import io.github.sinamehrad.insureflow.identity.adapter.out.persistence.repository.SpringDataUserRepository;
import io.github.sinamehrad.insureflow.identity.application.exception.EmailAlreadyRegisteredException;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserPersistenceAdapter implements UserRepository {

    private final SpringDataUserRepository repository;

    public UserPersistenceAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsByEmail(EmailAddress email) {
        return repository.existsByEmail(email.value());
    }

    @Override
    public Optional<User> findByEmail(EmailAddress email) {
        return repository.findByEmail(email.value()).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public User save(User user) {
        var entity = UserPersistenceMapper.toEntity(user);

        try {
            var savedEntity = repository.saveAndFlush(entity);

            return UserPersistenceMapper.toDomain(savedEntity);
        } catch (DataIntegrityViolationException exception) {
            Throwable cause = exception;
            while (cause != null) {
                if (cause instanceof ConstraintViolationException violation
                        && "uk_users_email".equalsIgnoreCase(
                        violation.getConstraintName())) {
                    throw new EmailAlreadyRegisteredException();
                }
                cause = cause.getCause();
            }
            throw exception;
        }
    }

}
