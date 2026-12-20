package cat.itacademy.s05.appointmentsapp.identity.application.port.out;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;

public interface IdentityProviderPort {

    KeycloakUserId createAccount(Email email);
    void sendAccountSetupEmail(KeycloakUserId keycloakUserId);
    void deleteUserAccount(KeycloakUserId keycloakUserId);

}
