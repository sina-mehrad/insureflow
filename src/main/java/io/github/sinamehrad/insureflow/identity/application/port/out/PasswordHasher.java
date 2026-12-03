package io.github.sinamehrad.insureflow.identity.application.port.out;

import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(String rawPassword);

    boolean matches(String rawPassword, PasswordHash passwordHash);

}
