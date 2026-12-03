package io.github.sinamehrad.insureflow.identity.adapter.out.persistence.mapper;

import io.github.sinamehrad.insureflow.identity.adapter.out.persistence.entity.UserJpaEntity;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static UserJpaEntity toEntity(User user) {
        return new UserJpaEntity(
                user.getId().value(),
                user.getEmail().value(),
                user.getPasswordHash().value(),
                user.getRole(),
                user.getCreatedAt());
    }

    public static User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
                new UserId(entity.getId()),
                new EmailAddress(entity.getEmail()),
                new PasswordHash(entity.getPasswordHash()),
                entity.getRole(),
                entity.getCreatedAt());
    }

}
