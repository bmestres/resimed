package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserAccountPersistenceAdapter implements UserAccountRepository {

    private final UserAccountDao dao;

    public UserAccountPersistenceAdapter(UserAccountDao dao) {
        this.dao = dao;
    }

    @Override
    public void save(UserAccount userAccount) {

        this.dao.save(UserAccountMapper.toEntity(userAccount));
    }

    @Override
    public Optional<UserAccount> findByEmail(Email email) {

        var userAccountJpaEntity = dao.findByEmail(email.value());

        return userAccountJpaEntity
                .map(entity-> UserAccountMapper.toDomain(entity));
    }

    @Override
    public Optional<UserAccount> findById(UserAccountId id) {

        var userAccountJpaEntity = dao.findById(id.value());

        return userAccountJpaEntity
                .map(entity-> UserAccountMapper.toDomain(entity));
    }

    @Override
    public Optional<UserAccount> findByKeycloakUserId(KeycloakUserId keycloakUserId) {

        var userAccountJpaEntity = dao.findByKeycloakUserId(keycloakUserId.value());

        return userAccountJpaEntity
                .map(entity-> UserAccountMapper.toDomain(entity));
    }
}
