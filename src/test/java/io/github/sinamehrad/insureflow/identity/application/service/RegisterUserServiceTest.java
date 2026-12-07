package io.github.sinamehrad.insureflow.identity.application.service;

import io.github.sinamehrad.insureflow.identity.application.exception.EmailAlreadyRegisteredException;
import io.github.sinamehrad.insureflow.identity.application.exception.PasswordPolicyViolationException;
import io.github.sinamehrad.insureflow.identity.application.port.in.RegisterUserCommand;
import io.github.sinamehrad.insureflow.identity.application.port.in.RegisterUserResult;
import io.github.sinamehrad.insureflow.identity.application.port.out.PasswordHasher;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegisterUserServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");
    private static final String PASSWORD = "a-long-test-password";
    private UserRepository userRepository;
    private PasswordHasher passwordHasher;
    private RegisterUserService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordHasher = mock(PasswordHasher.class);

        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

        service = new RegisterUserService(userRepository, passwordHasher, clock);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        RegisterUserCommand command = new RegisterUserCommand("Customer@Example.com", PASSWORD);

        EmailAddress email = new EmailAddress("customer@example.com");

        when(userRepository.existsByEmail(email)).thenReturn(false);

        when(passwordHasher.hash(PASSWORD)).thenReturn(new PasswordHash("encoded-password"));

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterUserResult result = service.register(command);

        assertNotNull(result.userId());
        assertEquals(email, result.email());
        assertEquals(UserRole.CUSTOMER, result.role());
        assertEquals(NOW, result.createdAt());

        verify(passwordHasher).hash(PASSWORD);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        EmailAddress email = new EmailAddress("customer@example.com");

        when(userRepository.existsByEmail(email)).thenReturn(true);

        RegisterUserCommand command = new RegisterUserCommand(email.value(), PASSWORD);

        assertThrows(EmailAlreadyRegisteredException.class, () -> service.register(command));

        verifyNoInteractions(passwordHasher);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectShortPassword() {
        RegisterUserCommand command = new RegisterUserCommand("customer@example.com", "123");

        assertThrows(PasswordPolicyViolationException.class, () -> service.register(command));

        verifyNoInteractions(passwordHasher, userRepository);
    }

    @Test
    void shouldRejectPasswordExceedingBcryptLimit() {
        RegisterUserCommand command = new RegisterUserCommand("customer@example.com", "a".repeat(73));

        assertThrows(PasswordPolicyViolationException.class, () -> service.register(command));

        verifyNoInteractions(passwordHasher, userRepository);
    }

    @Test
    void shouldRejectBlankPassword() {
        RegisterUserCommand command =
                new RegisterUserCommand("customer@example.com", "   ");

        assertThrows(
                PasswordPolicyViolationException.class,
                () -> service.register(command));

        verifyNoInteractions(passwordHasher, userRepository);
    }

    @Test
    void shouldRejectNullPassword() {
        RegisterUserCommand command =
                new RegisterUserCommand("customer@example.com", null);

        assertThrows(
                PasswordPolicyViolationException.class,
                () -> service.register(command));

        verifyNoInteractions(passwordHasher, userRepository);
    }

}
