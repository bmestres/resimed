package cat.itacademy.s05.appointmentsapp.identity.domain;

import cat.itacademy.s05.appointmentsapp.shared.domain.Role;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class UserAccount {

    private final UserAccountId id;
    private final KeycloakUserId keycloakUserId;
    private final Email email;
    private final PasswordHash passwordHash;
    private final Role role;
    private final boolean active;
    private final Instant createdAt;

    private UserAccount(UserAccountId id,
                        KeycloakUserId keycloakUserId,
                        Email email,
                        PasswordHash passwordHash,
                        Role role,
                        boolean active,
                        Instant createdAt) {

        checkInputData(id, email, role, createdAt);

        this.id = id;
        this.keycloakUserId = keycloakUserId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.active = active;
        this.role = role;
        this.createdAt = createdAt;
    }

    public UserAccountId getId() {
        return this.id;
    }

    public Optional<KeycloakUserId> getKeycloakUserId() {
        return Optional.ofNullable(keycloakUserId);
    }
    public Email getEmail() {
        return this.email;
    }

    public Optional<PasswordHash> getPasswordHash() {
        return Optional.ofNullable(this.passwordHash);
    }

    public boolean isActive() {
        return this.active;
    }

    public Role getRole() {
        return this.role;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public static UserAccount create(UserAccountId id, KeycloakUserId keycloakUserId, Email email, Role role, Instant createdAt) {
        return new UserAccount(id, keycloakUserId, email, null, role, false, createdAt);
    }

    public static UserAccount recreate(UserAccountId id, Email email, PasswordHash passwordHash, Role role, boolean active, Instant createdAt, KeycloakUserId keycloakUserId) {
        return new UserAccount(id, keycloakUserId, email, passwordHash, role, active, createdAt);
    }

    public boolean canLogIn() {
        return this.active && this.passwordHash != null;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserAccount that = (UserAccount) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private static void checkInputData(UserAccountId id, Email email, Role role, Instant createdAt) {
        if(id == null) {
            throw new IllegalArgumentException("UserAccountId must not be NULL");
        }
        if(email == null) {
            throw new IllegalArgumentException("Email must not be NULL");
        }
        if(role == null) {
            throw new IllegalArgumentException("Role must not be NULL");
        }
        if(createdAt == null) {
            throw new IllegalArgumentException("CreatedAt must not be NULL");
        }
    }
}
