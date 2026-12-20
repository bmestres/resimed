package cat.itacademy.s05.appointmentsapp.identity.adapter.out.keycloak;

import cat.itacademy.s05.appointmentsapp.identity.application.EmailAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IdentityProviderPort;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

public class KeycloakIdentityProviderAdapter implements IdentityProviderPort {

    private static final List<String> ACCOUNT_SETUP_ACTIONS = List.of(
            "UPDATE_PASSWORD",
            "VERIFY_EMAIL");

    private final RestClient restClient;

    public KeycloakIdentityProviderAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public KeycloakUserId createAccount(Email email) {

        try {
            var response = restClient.post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new KeycloakUserRepresentation(email.value(), email.value(), true))
                    .retrieve()
                    .toBodilessEntity();

            var location = Objects.requireNonNull(response.getHeaders().getLocation(),
                    "Keycloak did not return the new user's location");

            var path = location.getPath();

            return new KeycloakUserId(path.substring(path.lastIndexOf('/') + 1));

        } catch (HttpClientErrorException.Conflict e){

            throw new EmailAlreadyExistsException();
        }
    }

    @Override
    public void sendAccountSetupEmail(KeycloakUserId keycloakUserId) {
        restClient.put()
                .uri("/users/{id}/execute-actions-email", keycloakUserId.value())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ACCOUNT_SETUP_ACTIONS)
                .retrieve()
                .toBodilessEntity();

    }

    @Override
    public void deleteUserAccount(KeycloakUserId userId) {

        try {
            restClient.delete()
                    .uri("/users/{id}", userId.value())
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
        }

    }
}
