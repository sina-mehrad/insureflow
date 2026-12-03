package io.github.sinamehrad.insureflow.identity.application.port.in;

public interface AuthenticateUserUseCase {

    AuthenticationResult authenticate(AuthenticateUserCommand command);

}
