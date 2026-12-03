package cat.itacademy.s05.appointmentsapp.identity.application.port.out;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;

import java.util.Optional;

public interface UserAccountPort {
    Optional<UserAccount> findByEmail(Email email);
}
