package cat.itacademy.s05.appointmentsapp.identity.application.port.in;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;

public interface RegisterUserAccountUseCase {

    UserAccountId register(Email email, Role role);
}
