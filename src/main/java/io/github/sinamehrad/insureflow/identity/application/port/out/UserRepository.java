package io.github.sinamehrad.insureflow.identity.application.port.out;

import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    boolean existsByEmail(EmailAddress email);

    Optional<User> findByEmail(EmailAddress email);

    User save(User user);

}
