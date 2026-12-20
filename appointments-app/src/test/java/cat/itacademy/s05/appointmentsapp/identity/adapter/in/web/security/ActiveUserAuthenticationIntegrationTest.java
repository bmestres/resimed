package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountDao;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaEntity;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
@Testcontainers
@Transactional
public class ActiveUserAuthenticationIntegrationTest {

    private static final String REALM = "resimed";
    private static final String KEYCLOAK_USER_ID =  "8c0f3f8e-1b2a-4c3d-9e4f-5a6b7c8d9e0f";
    private static final String USERNAME = "user@resimed.test";
    private static final String PASSWORD = "test-password";

    @Container
    static final KeycloakContainer keycloak = new KeycloakContainer("quay.io/keycloak/keycloak:26.8.3")
            .withRealmImportFile("/keycloak/resimed-realm.json");

    @DynamicPropertySource
    static void keycloakProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                ()-> keycloak.getIssuerUrl(REALM));
    }

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserAccountDao repository;


    private final UUID id = UUID.randomUUID();

    /*
    Response 403 means authentication passed and authorization not
     */
    @Test
    void requestWithActiveUserShouldPassAuthentication() throws Exception {
        saveUser(true);
        mockMvc.perform(get("/any/path")
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenFrom("resimed-test"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithDeactivatedUserShouldReturnUnauthorized() throws Exception {
        saveUser(false);
        mockMvc.perform(get("/any/path")
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenFrom("resimed-test"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithUnknownUserShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/any/path")
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenFrom("resimed-test"))))
                .andExpect(status().isUnauthorized());

    }

    @Test
    void requestWithWrongAudienceShouldReturnUnauthorized() throws Exception {
        saveUser(true);
        mockMvc.perform(get("/any/path")
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenFrom("resimed-test-no-audience"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithoutTokenShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/any/path"))
                .andExpect(status().isUnauthorized());
    }

    private void saveUser(boolean active) {

        Instant createdAt = Instant.parse("1970-01-01T00:00:00Z");

        var userAccountJpaEntity = new UserAccountJpaEntity(
                this.id,
                "valid@email.com",
                "ValidPasswordHash",
                Role.STAFF,
                active,
                createdAt,
                KEYCLOAK_USER_ID);

        this.repository.saveAndFlush(userAccountJpaEntity);
    }

    private String tokenFrom(String clientId) {
        return keycloak.getAccessToken(REALM, clientId, USERNAME, PASSWORD);
    }

    private static String bearer(String token) {
        return String.format("Bearer %s", token);
    }
}
