package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.identity.domain.*;

public class UserAccountMapper {

    private UserAccountMapper() {}

    static UserAccount toDomain(UserAccountJpaEntity entity) {

        PasswordHash passwordHash = null;
        KeycloakUserId keycloakUserId = null;

        if(entity.getPasswordHash() != null) {
            passwordHash = new PasswordHash(entity.getPasswordHash());
        }

        if(entity.getKeycloakUserId() != null) {
            keycloakUserId = new KeycloakUserId(entity.getKeycloakUserId());
        }

        return UserAccount.recreate(
                new UserAccountId(entity.getId()),
                new Email(entity.getEmail()),
                passwordHash,
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt(),
                keycloakUserId);
    }

    static UserAccountJpaEntity toEntity(UserAccount userAccount) {


        return new UserAccountJpaEntity(
                userAccount.getId().value(),
                userAccount.getEmail().value(),
                userAccount.getPasswordHash()
                        .map(passwordHash -> passwordHash.value()).orElse(null),
                userAccount.getRole(),
                userAccount.isActive(),
                userAccount.getCreatedAt(),
                userAccount.getKeycloakUserId()
                        .map(userId-> userId.value()).orElse(null)
                );
    }
}
