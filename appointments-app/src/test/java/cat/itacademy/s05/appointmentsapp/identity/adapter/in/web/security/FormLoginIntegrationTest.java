package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountDao;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaEntity;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
@Transactional
class FormLoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountDao repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final UUID id = UUID.randomUUID();

    private static final Instant CREATED_AT = Instant.parse("1970-01-01T00:00:00Z");

    private static final String VALID_RAW_PASSWORD = "ValidRawPassword";

    private static final String VALID_EMAIL = "valid@email.com";

    @BeforeEach
    void setup() {

        var activeUser = new UserAccountJpaEntity(
                id,
                VALID_EMAIL,
                this.passwordEncoder.encode(VALID_RAW_PASSWORD),
                Role.ADMIN,
                true,
                CREATED_AT, null);

        var inactiveUser = new UserAccountJpaEntity(
                UUID.randomUUID(),
                "inactive@email.com",
                this.passwordEncoder.encode(VALID_RAW_PASSWORD),
                Role.STAFF,
                false,
                CREATED_AT,
                null);

        repository.saveAndFlush(activeUser);
        repository.saveAndFlush(inactiveUser);
    }

    @Test
    void activeUserWithValidPasswordShouldBeAuthenticated() throws Exception {

        this.mockMvc
                .perform(formLogin().user(VALID_EMAIL).password(VALID_RAW_PASSWORD))
                .andExpect(authenticated().withUsername(id.toString()).withRoles("ADMIN"));
    }

    @Test
    void wrongPasswordShouldBeRejected() throws Exception {

        this.mockMvc
                .perform(formLogin().user(VALID_EMAIL).password("InvalidPassword"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));

    }

    @Test
    void inactiveUserShouldBeRejected() throws Exception {
        this.mockMvc
                .perform(formLogin().user("inactive@email.com").password(VALID_RAW_PASSWORD))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}