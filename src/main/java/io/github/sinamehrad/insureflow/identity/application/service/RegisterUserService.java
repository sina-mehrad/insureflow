package io.github.sinamehrad.insureflow.identity.application.service;

import io.github.sinamehrad.insureflow.identity.application.exception.EmailAlreadyRegisteredException;
import io.github.sinamehrad.insureflow.identity.application.port.in.RegisterUserCommand;
import io.github.sinamehrad.insureflow.identity.application.port.in.RegisterUserResult;
import io.github.sinamehrad.insureflow.identity.application.port.in.RegisterUserUseCase;
import io.github.sinamehrad.insureflow.identity.application.port.out.PasswordHasher;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.application.exception.PasswordPolicyViolationException;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;

import java.nio.charset.StandardCharsets;
import java.time.Clock;

public class RegisterUserService implements RegisterUserUseCase {

    private static final int MIN_PASSWORD_LENGTH = 15;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    public RegisterUserService(UserRepository userRepository,
                               PasswordHasher passwordHasher,
                               Clock clock) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    @Override
    public RegisterUserResult register(RegisterUserCommand command) {
        EmailAddress email = new EmailAddress(command.email());

        validatePassword(command.rawPassword());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        PasswordHash passwordHash = passwordHasher.hash(command.rawPassword());

        User user = User.register(UserId.generate(), email, passwordHash, clock.instant());

        User savedUser = userRepository.save(user);

        return new RegisterUserResult(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getCreatedAt());
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new PasswordPolicyViolationException("Password cannot be blank");
        }

        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new PasswordPolicyViolationException("Password must contain at least 15 characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new PasswordPolicyViolationException("Password cannot exceed 72 bytes");
        }
    }

}
