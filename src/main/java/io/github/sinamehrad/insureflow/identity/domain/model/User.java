package io.github.sinamehrad.insureflow.identity.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class User {

    private final UserId id;
    private final EmailAddress email;
    private final PasswordHash passwordHash;
    private final UserRole role;
    private final Instant createdAt;

    private User(UserId id,
                 EmailAddress email,
                 PasswordHash passwordHash,
                 UserRole role,
                 Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.role = Objects.requireNonNull(role);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static User register(UserId id,
                                EmailAddress email,
                                PasswordHash passwordHash,
                                Instant createdAt) {

        return new User(id, email, passwordHash, UserRole.CUSTOMER, createdAt);
    }

    public static User reconstitute(UserId id,
                                    EmailAddress email,
                                    PasswordHash passwordHash,
                                    UserRole role,
                                    Instant createdAt) {

        return new User(id, email, passwordHash, role, createdAt);
    }

    public UserId getId() {
        return id;
    }

    public EmailAddress getEmail() {
        return email;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof User user)) {
            return false;
        }

        return id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

}
