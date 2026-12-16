package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
public class AuthorizationServerEndpointsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void metadataEndpointShouldBeAvailable() throws Exception {

        mockMvc.perform(get("/.well-known/oauth-authorization-server"))
                .andExpect(status().isOk());
    }

    @Test
    void jwkEndpointShouldBeAvailable() throws Exception {

        mockMvc.perform(get("/oauth2/jwks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].kid").value("resimed-2026-12"));
    }

    @Test
    void loginPageShouldBeAvailable() throws Exception {

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void authorizeRequestFromBrowserShouldRedirectToLogin() throws Exception {

        mockMvc.perform(get("/oauth2/authorize")
                .accept(MediaType.TEXT_HTML)
                        .queryParam("response_type", "code")
                        .queryParam("client_id", "resimed-spa")
                        .queryParam("redirect_uri", "http://127.0.0.1:5173/callback")
                        .queryParam("code_challenge", "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM")
                        .queryParam("code_challenge_method", "S256"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
