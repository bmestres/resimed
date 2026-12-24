package cat.itacademy.s05.appointmentsapp.identity.adapter.out.keycloak;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeCommand;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IdentityProviderPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffCommand;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClientResponseException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
@Testcontainers
public class KeycloakIdentityProviderAdapterIntegrationTest {

    private static final String REALM = "resimed";

    @Container
    static final KeycloakContainer keycloak = new KeycloakContainer("quay.io/keycloak/keycloak:26.8.3")
            .withRealmImportFile("/keycloak/resimed-realm.json");

    @DynamicPropertySource
    static void keycloakProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                ()-> keycloak.getIssuerUrl(REALM));
        registry.add("spring.security.oauth2.client.provider.keycloak.token-uri",
                ()-> keycloak.getTokenEndpoint(REALM));
        registry.add("resimed.keycloak.admin-url",
                ()-> String.format("%s/admin/realms/%s", keycloak.getAuthServerUrl(), REALM));
    }

    @Autowired
    IdentityProviderPort identityProviderPort;

    @Autowired
    RegisterCareHomeUseCase registerCareHomeUseCase;

    @Autowired
    RegisterStaffUseCase registerStaffUseCase;

    @Autowired
    UserAccountRepository userAccountRepository;

    @Test
    void createAccountShouldReturnKeycloakUserId() {
        var keycloakUserId = identityProviderPort.createAccount( new Email("create@resimed.test"));

        assertThat(keycloakUserId.value()).isNotBlank();
    }

    @Test
    void deleteAccountShouldBeGoneFromKeycloak() {

        var email = new Email("delete@resimed.test");

        var keycloakUserId = identityProviderPort.createAccount(email);

        identityProviderPort.deleteUserAccount(keycloakUserId);

        assertThat(identityProviderPort.createAccount(email).value()).isNotBlank();
    }

    @Test
    void delateUnknownAccountShouldNotFail() {

        var unknown = new KeycloakUserId(UUID.randomUUID().toString());

        assertDoesNotThrow(()-> identityProviderPort.deleteUserAccount(unknown));
    }

    @Test
    void failedStaffRegistrationShouldLeaveNothingBehind() {

        var email = new Email("email@resimed.test");


        var careHomeId = registerCareHomeUseCase.register(new RegisterCareHomeCommand("Rollback home"));

        assertThrows(RestClientResponseException.class,
                ()-> registerStaffUseCase.register(new RegisterStaffCommand(careHomeId, email)));

        assertThat(userAccountRepository.findByEmail(email)).isEmpty();
        assertThat(identityProviderPort.createAccount(email).value()).isNotBlank();
    }
}
