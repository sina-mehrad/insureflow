package io.github.sinamehrad.insureflow.identity.application.port.in;

public interface RegisterUserUseCase {

    RegisterUserResult register(RegisterUserCommand command);

}
