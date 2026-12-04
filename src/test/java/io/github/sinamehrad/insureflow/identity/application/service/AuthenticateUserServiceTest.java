package io.github.sinamehrad.insureflow.identity.application.service;

import io.github.sinamehrad.insureflow.identity.application.exception.InvalidCredentialsException;
import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.application.port.in.AuthenticateUserCommand;
import io.github.sinamehrad.insureflow.identity.application.port.in.AuthenticationResult;
import io.github.sinamehrad.insureflow.identity.application.port.out.AccessTokenGenerator;
import io.github.sinamehrad.insureflow.identity.application.port.out.PasswordHasher;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthenticateUserServiceTest {

    private static final String EMAIL = "customer@example.com";
    private static final String PASSWORD = "correct-password";
    private static final PasswordHash PASSWORD_HASH = new PasswordHash("encoded-password");
    private UserRepository userRepository;
    private PasswordHasher passwordHasher;
    private AccessTokenGenerator accessTokenGenerator;
    private AuthenticateUserService service;
    private User user;
    private AccessToken accessToken;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordHasher = mock(PasswordHasher.class);
        accessTokenGenerator = mock(AccessTokenGenerator.class);

        service = new AuthenticateUserService(userRepository, passwordHasher, accessTokenGenerator);

        user = User.reconstitute(UserId.generate(), new EmailAddress(EMAIL), PASSWORD_HASH, UserRole.CUSTOMER, Instant.parse("2026-12-03T10:00:00Z"));

        accessToken = new AccessToken("test-jwt-token", Instant.parse("2026-12-03T11:00:00Z"));
    }

    @Test
    void shouldAuthenticateUserSuccessfully() {
        AuthenticateUserCommand command = new AuthenticateUserCommand(EMAIL, PASSWORD);

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        when(passwordHasher.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);

        when(accessTokenGenerator.generate(user.getId(), user.getRole())).thenReturn(accessToken);

        AuthenticationResult result = service.authenticate(command);

        assertEquals(user.getId(), result.userId());
        assertEquals(user.getEmail(), result.email());
        assertEquals(user.getRole(), result.role());
        assertEquals(accessToken, result.accessToken());

        verify(passwordHasher).matches(PASSWORD, PASSWORD_HASH);

        verify(accessTokenGenerator).generate(user.getId(), user.getRole());
    }

    @Test
    void shouldRejectUnknownEmail() {
        AuthenticateUserCommand command = new AuthenticateUserCommand(EMAIL, PASSWORD);

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> service.authenticate(command));

        verifyNoInteractions(passwordHasher, accessTokenGenerator);
    }

    @Test
    void shouldRejectIncorrectPassword() {
        AuthenticateUserCommand command = new AuthenticateUserCommand(EMAIL, "incorrect-password");

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        when(passwordHasher.matches("incorrect-password", PASSWORD_HASH)).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> service.authenticate(command));

        verify(accessTokenGenerator, never()).generate(any(), any());
    }

    @Test
    void shouldRejectPasswordExceedingBcryptLimit() {
        // 37 characters, but 74 bytes in UTF-8.
        String oversizedPassword = "é".repeat(37);

        AuthenticateUserCommand command =
                new AuthenticateUserCommand(EMAIL, oversizedPassword);

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        assertThrows(
                InvalidCredentialsException.class,
                () -> service.authenticate(command));

        verifyNoInteractions(passwordHasher, accessTokenGenerator);
    }

    @Test
    void shouldRejectNullPassword() {
        AuthenticateUserCommand command =
                new AuthenticateUserCommand(EMAIL, null);

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        assertThrows(
                InvalidCredentialsException.class,
                () -> service.authenticate(command));

        verifyNoInteractions(passwordHasher, accessTokenGenerator);
    }

}
