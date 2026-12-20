package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_account")
public class UserAccountJpaEntity {

    @Id
    private UUID id;

    @Column(name = "keycloak_user_id")
    private String keycloakUserId;

    @Column(name = "email")
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role;

    @Column(name = "active")
    private boolean isActive;

    @Column(name = "created_at")
    private Instant createdAt;

    protected UserAccountJpaEntity() {}

    public UserAccountJpaEntity(UUID id,
                                String email,
                                String passwordHash,
                                Role role,
                                boolean isActive,
                                Instant createdAt,
                                String keycloakUserId) {
        this.id = id;
        this.keycloakUserId = keycloakUserId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getKeycloakUserId() {
        return keycloakUserId;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
