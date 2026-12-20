package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountDao extends JpaRepository<UserAccountJpaEntity, UUID> {
    Optional<UserAccountJpaEntity> findByEmail(String email);
    Optional<UserAccountJpaEntity> findByKeycloakUserId(String keycloakUserId);
}
