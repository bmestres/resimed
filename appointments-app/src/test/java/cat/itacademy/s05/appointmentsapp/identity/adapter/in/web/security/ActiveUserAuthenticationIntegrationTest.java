package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaEntity;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaRepository;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.AccessTokenIssuerPort;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
@Transactional
public class ActiveUserAuthenticationIntegrationTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserAccountJpaRepository repository;
    @Autowired
    AccessTokenIssuerPort accessTokenIssuer;

    private final UUID id = UUID.randomUUID();

    /*
    Response 403 means authentication passed and authorization not
     */
    @Test
    void requestWithActiveUserShouldPassAuthentication() throws Exception {
        saveUser(true);
        mockMvc.perform(get("/any/path")
                .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", makeToken())))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithDeactivatedUserShouldReturnUnauthorized() throws Exception {
        saveUser(false);
        mockMvc.perform(get("/any/path")
                .header(HttpHeaders.AUTHORIZATION, String.format("Bearer %s", makeToken())))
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
                createdAt
        );

        this.repository.saveAndFlush(userAccountJpaEntity);
    }

    private String makeToken() {
        return this.accessTokenIssuer.issue(new UserAccountId(this.id), Role.STAFF).value();
    }
}
