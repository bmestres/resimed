package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;

import java.util.Optional;

public class UserAccountPersistenceAdapter implements UserAccountRepository {

    private final UserAccountJpaRepository repository;

    public UserAccountPersistenceAdapter(UserAccountJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<UserAccount> findByEmail(Email email) {

        var userAccountJpaEntity = repository.findByEmail(email.value());

        return userAccountJpaEntity
                .map(entity-> UserAccountMapper.toDomain(entity));
    }

    @Override
    public Optional<UserAccount> findById(UserAccountId id) {

        var userAccountJpaEntity = repository.findById(id.value());

        return userAccountJpaEntity
                .map(entity-> UserAccountMapper.toDomain(entity));
    }
}
