package io.github.sinamehrad.insureflow.identity.adapter.out.security;

import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {

    private static final String RAW_PASSWORD = "correct-horse-battery-staple";
    private BCryptPasswordHasher passwordHasher;

    @BeforeEach
    void setUp() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

        passwordHasher = new BCryptPasswordHasher(passwordEncoder);
    }

    @Test
    void shouldHashRawPassword() {
        PasswordHash passwordHash = passwordHasher.hash(RAW_PASSWORD);

        assertNotNull(passwordHash);
        assertNotEquals(RAW_PASSWORD, passwordHash.value());
    }

    @Test
    void shouldMatchCorrectPassword() {
        PasswordHash passwordHash = passwordHasher.hash(RAW_PASSWORD);

        boolean matches = passwordHasher.matches(RAW_PASSWORD, passwordHash);

        assertTrue(matches);
    }

    @Test
    void shouldNotMatchIncorrectPassword() {
        PasswordHash passwordHash = passwordHasher.hash(RAW_PASSWORD);

        boolean matches = passwordHasher.matches("incorrect-password", passwordHash);

        assertFalse(matches);
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        PasswordHash firstHash = passwordHasher.hash(RAW_PASSWORD);

        PasswordHash secondHash = passwordHasher.hash(RAW_PASSWORD);

        assertNotEquals(firstHash, secondHash);

        assertTrue(passwordHasher.matches(RAW_PASSWORD, firstHash));

        assertTrue(passwordHasher.matches(RAW_PASSWORD, secondHash));
    }

}
