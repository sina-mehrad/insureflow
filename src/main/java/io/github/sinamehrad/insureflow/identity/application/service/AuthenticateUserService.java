package io.github.sinamehrad.insureflow.identity.application.service;

import io.github.sinamehrad.insureflow.identity.application.exception.InvalidCredentialsException;
import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.application.port.in.AuthenticateUserCommand;
import io.github.sinamehrad.insureflow.identity.application.port.in.AuthenticateUserUseCase;
import io.github.sinamehrad.insureflow.identity.application.port.in.AuthenticationResult;
import io.github.sinamehrad.insureflow.identity.application.port.out.AccessTokenGenerator;
import io.github.sinamehrad.insureflow.identity.application.port.out.PasswordHasher;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.User;

import java.nio.charset.StandardCharsets;

public final class AuthenticateUserService implements AuthenticateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AccessTokenGenerator accessTokenGenerator;

    public AuthenticateUserService(UserRepository userRepository,
                                   PasswordHasher passwordHasher,
                                   AccessTokenGenerator accessTokenGenerator) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.accessTokenGenerator = accessTokenGenerator;
    }

    @Override
    public AuthenticationResult authenticate(AuthenticateUserCommand command) {
        EmailAddress email = new EmailAddress(command.email());

        User user = userRepository.findByEmail(email).orElseThrow(InvalidCredentialsException::new);

        if (command.rawPassword() == null || command.rawPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidCredentialsException();
        }

        boolean passwordMatches = passwordHasher.matches(command.rawPassword(), user.getPasswordHash());

        if (!passwordMatches) {
            throw new InvalidCredentialsException();
        }

        AccessToken accessToken = accessTokenGenerator.generate(user.getId(), user.getRole());

        return new AuthenticationResult(user.getId(), user.getEmail(), user.getRole(), accessToken);
    }

}
