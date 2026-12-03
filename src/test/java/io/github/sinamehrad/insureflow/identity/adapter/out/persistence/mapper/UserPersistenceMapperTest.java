package io.github.sinamehrad.insureflow.identity.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserPersistenceMapperTest {

    @Test
    void shouldMapDomainToEntityAndBack() {
        User original = User.register(
                UserId.generate(),
                new EmailAddress("customer@example.com"),
                new PasswordHash("encoded-password"),
                Instant.parse("2026-12-03T10:00:00Z")
        );

        var entity = UserPersistenceMapper.toEntity(original);

        User restored = UserPersistenceMapper.toDomain(entity);

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getEmail(), restored.getEmail());
        assertEquals(original.getPasswordHash(), restored.getPasswordHash());
        assertEquals(original.getRole(), restored.getRole());
        assertEquals(original.getCreatedAt(), restored.getCreatedAt());
    }

}
