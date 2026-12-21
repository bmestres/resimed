package cat.itacademy.s05.appointmentsapp.identity.application.port.out;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;

import java.util.Optional;

public interface UserAccountRepository {
    void save(UserAccount userAccount);
    Optional<UserAccount> findByEmail(Email email);
    Optional<UserAccount> findById(UserAccountId id);
    Optional<UserAccount> findByKeycloakUserId(KeycloakUserId keycloakUserId);
}
