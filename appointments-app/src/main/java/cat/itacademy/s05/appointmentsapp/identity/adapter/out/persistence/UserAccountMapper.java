package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.identity.domain.*;

public class UserAccountMapper {

    private UserAccountMapper() {}

    static UserAccount toDomain(UserAccountJpaEntity entity) {

        KeycloakUserId keycloakUserId = null;

        if(entity.getKeycloakUserId() != null) {
            keycloakUserId = new KeycloakUserId(entity.getKeycloakUserId());
        }

        return UserAccount.recreate(
                new UserAccountId(entity.getId()),
                new Email(entity.getEmail()),
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt(),
                keycloakUserId);
    }

    static UserAccountJpaEntity toEntity(UserAccount userAccount) {


        return new UserAccountJpaEntity(
                userAccount.getId().value(),
                userAccount.getEmail().value(),
                userAccount.getRole(),
                userAccount.isActive(),
                userAccount.getCreatedAt(),
                userAccount.getKeycloakUserId()
                        .map(userId-> userId.value()).orElse(null)
                );
    }
}
