package cat.itacademy.s05.appointmentsapp.identity.application.port.out;

import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;

public interface AccessTokenIssuerPort {
    IssuedAccessToken issue(UserAccountId userAccountId, Role role);
}
