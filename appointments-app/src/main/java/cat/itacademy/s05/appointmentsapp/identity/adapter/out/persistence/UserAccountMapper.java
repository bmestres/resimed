package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;

public class UserAccountMapper {

    private UserAccountMapper() {}

    static UserAccount toDomain(UserAccountJpaEntity entity) {

        PasswordHash passwordHash = null;

        if(entity.getPasswordHash() != null) {
            passwordHash = new PasswordHash(entity.getPasswordHash());
        }

        return UserAccount.recreate(
                new UserAccountId(entity.getId()),
                new Email(entity.getEmail()),
                passwordHash,
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt()
        );
    }

    static UserAccountJpaEntity toEntity(UserAccount userAccount) {

        return new UserAccountJpaEntity(
                userAccount.getId().value(),
                userAccount.getEmail().value(),
                userAccount.getPasswordHash()
                        .map(passwordHash -> passwordHash.value()).orElse(null),
                userAccount.getRole(),
                userAccount.isActive(),
                userAccount.getCreatedAt()
        );
    }
}
