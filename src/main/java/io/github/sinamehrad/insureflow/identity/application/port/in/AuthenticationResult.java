package io.github.sinamehrad.insureflow.identity.application.port.in;

import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;

public record AuthenticationResult(UserId userId,
                                   EmailAddress email,
                                   UserRole role,
                                   AccessToken accessToken) {

}
