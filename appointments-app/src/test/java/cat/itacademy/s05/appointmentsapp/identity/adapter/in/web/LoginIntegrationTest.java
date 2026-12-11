package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaEntity;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaRepository;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import com.jayway.jsonpath.JsonPath;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
@Transactional
public class LoginIntegrationTest {

    private final UUID id = UUID.randomUUID();

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserAccountJpaRepository repository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    JwtDecoder jwtDecoder;

    @BeforeEach
    void setup() {

        String emailValue = "valid@email.com";
        String passwordHashValue = passwordEncoder.encode("validPassword");
        Role role = Role.ADMIN;
        boolean isActive = true;
        Instant createdAt = Instant.parse("1970-01-01T00:00:00Z");

        var userAccountJpaEntity = new UserAccountJpaEntity(
                id,
                emailValue,
                passwordHashValue,
                role,
                isActive,
                createdAt
        );

        repository.saveAndFlush(userAccountJpaEntity);
    }


    @Test
    void loginWithValidCredentialsShouldReturnToken() throws Exception {

        String body = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "valid@email.com", "password": "validPassword"}
                        """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        var token = JsonPath.read(body, "$.accessToken");
        var jwt = jwtDecoder.decode(String.format("%s", token));

        assertThat(jwt.getSubject()).isEqualTo(String.format("%s", id));
        assertThat(jwt.getClaimAsString("role")).isEqualTo("ADMIN");
        assertThat(jwt.getExpiresAt()).isEqualTo(jwt.getIssuedAt().plus(Duration.ofHours(1)));
    }

    @Test
    void loginWithWrongPasswordShouldReturnUnauthorized() throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "valid@email.com", "password": "wrong-password"}
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }
}
