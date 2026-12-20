package cat.itacademy.s05.appointmentsapp.shared.adapter.in.web.security;


import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
public class HealthEndpointIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void healthWithotTokenShouldBeUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void anyOtherActuatorEndpointsWithoutTokenShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/actuator/**"))
                .andExpect(status().isUnauthorized());
    }
}
