package io.github.sinamehrad.insureflow.identity.application.port.out;

import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;

public interface AccessTokenGenerator {

    AccessToken generate(UserId userId, UserRole role);

}
