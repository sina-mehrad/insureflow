package io.github.sinamehrad.insureflow.identity.adapter.out.persistence;

import io.github.sinamehrad.insureflow.identity.application.exception.EmailAlreadyRegisteredException;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserPersistenceAdapterTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-03T10:00:00Z");
    private final List<UserId> createdUserIds = new ArrayList<>();
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanUp() {
        for (UserId userId : createdUserIds) {
            jdbcTemplate.update(
                    "DELETE FROM users WHERE id = ?",
                    userId.value()
            );
        }
    }

    @Test
    void shouldSaveUser() {
        User user = createUser(generateEmail());

        User savedUser = userRepository.save(user);

        assertAll(
                () -> assertEquals(user.getId(), savedUser.getId()),
                () -> assertEquals(user.getEmail(), savedUser.getEmail()),
                () -> assertEquals(user.getPasswordHash(), savedUser.getPasswordHash()),
                () -> assertEquals(user.getRole(), savedUser.getRole()),
                () -> assertEquals(user.getCreatedAt(), savedUser.getCreatedAt()));

        assertTrue(userRepository.existsByEmail(user.getEmail()));
    }

    @Test
    void shouldFindUserByEmail() {
        User user = createUser(generateEmail());

        userRepository.save(user);

        User foundUser = userRepository.findByEmail(user.getEmail())
                .orElseThrow();

        assertAll(
                () -> assertEquals(user.getId(), foundUser.getId()),
                () -> assertEquals(user.getEmail(), foundUser.getEmail()),
                () -> assertEquals(user.getPasswordHash(), foundUser.getPasswordHash()),
                () -> assertEquals(user.getRole(), foundUser.getRole()),
                () -> assertEquals(user.getCreatedAt(), foundUser.getCreatedAt()));
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        User user = createUser(generateEmail());

        userRepository.save(user);

        assertTrue(userRepository.existsByEmail(user.getEmail()));
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {
        EmailAddress email = generateEmail();

        assertFalse(userRepository.existsByEmail(email));

        assertTrue(userRepository.findByEmail(email).isEmpty());
    }

    @Test
    void shouldRejectDuplicateEmail() {
        EmailAddress email = generateEmail();

        User firstUser = createUser(email);
        User secondUser = createUser(email);

        userRepository.save(firstUser);

        assertThrows(
                EmailAlreadyRegisteredException.class,
                () -> userRepository.save(secondUser));

        User existingUser = userRepository.findByEmail(email).orElseThrow();

        assertEquals(firstUser.getId(), existingUser.getId());
    }

    private User createUser(EmailAddress email) {
        UserId userId = UserId.generate();

        createdUserIds.add(userId);

        return User.register(
                userId,
                email,
                new PasswordHash("test-password-hash"),
                CREATED_AT);
    }

    private EmailAddress generateEmail() {
        return new EmailAddress("integration-" + UUID.randomUUID() + "@example.com");
    }

}
