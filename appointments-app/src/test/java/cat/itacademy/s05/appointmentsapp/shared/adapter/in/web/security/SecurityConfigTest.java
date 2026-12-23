package cat.itacademy.s05.appointmentsapp.shared.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.carehome.adapter.in.web.CareHomeController;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import cat.itacademy.s05.appointmentsapp.staff.adapter.in.web.StaffController;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import cat.itacademy.s05.appointmentsapp.staff.domain.StaffId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest({CareHomeController.class, StaffController.class})
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterStaffUseCase registerStaffUseCase;

    @MockitoBean
    private RegisterCareHomeUseCase registerCareHomeUseCase;

    @MockitoBean
    Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @BeforeEach
    void setup() {
        when(jwtDecoder.decode(any()))
                .thenThrow(new BadJwtException("Invalid token"));
    }

    @Test
    void registerCareHomeAsAdminShouldBeAllowed() throws Exception {

        when(registerCareHomeUseCase.register(any()))
                .thenReturn(new CareHomeId(UUID.randomUUID()));

        mockMvc.perform(post("/care-homes")
                .with(user("admin").roles(Role.ADMIN.name()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "Care Home A"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"STAFF", "REFERENT"})
    void registerCareHomeWithOtherRoleShouldBeForbidden(Role role) throws Exception {
        mockMvc.perform(post("/care-homes")
                        .with(user("user").roles(role.name()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                            "name": "Care Home A"
                            }
                            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerCareHomeWithoutTokenShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(post("/care-homes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                            "name": "Care Home A"
                            }
                            """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithoutTokenShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/any/path"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithInvalidTokenShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/any/path").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void requestWithUserOfAnyRoleShouldBeForbidden(Role role) throws Exception {
        mockMvc.perform(get("/any/path").with(user("user").roles(role.name())))
                .andExpect(status().isForbidden());
    }

    @Test
    void responseShouldChallengeForBearerNotBasic() throws Exception {
        mockMvc.perform(get("/any/path"))
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")));
    }

    @Test
    void unauthorizedResponseShouldBeProblemDetail() throws Exception {
        mockMvc.perform(get("/any/path"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Authentication required"));
    }

    @Test
    void invalidTokenResponseShouldBeProblemDetail() throws Exception {
        mockMvc.perform(get("/any/path").header(HttpHeaders.AUTHORIZATION, "Bearer false"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Authentication required"));
    }

    @Test
    void forbiddenResponseShouldBeProblemDetail() throws Exception {
        mockMvc.perform(get("/any/path").with(user("user").roles("STAFF")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value("Permission denied"));
    }

    @Test
    void registerStaffAsAdminShouldBeAllowed() throws Exception {

        when(registerStaffUseCase.register(any()))
                .thenReturn(new StaffId(UUID.randomUUID()));

        mockMvc.perform(post("/care-homes/{id}/staff", UUID.randomUUID())
                .with(user("admin").roles(Role.ADMIN.name()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "email": "name@carehome-name.com"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"STAFF", "REFERENT"})
    void nonAdminsShouldNotBeAllowedToRegisterStaff(Role role) throws Exception {

        mockMvc.perform(post("/care-homes/{id}/staff", UUID.randomUUID())
                .with(user("user").roles(role.name()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "email": "name@carehome-name.com"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerStaffWithoutTokenShouldReturnUnauthorized() throws Exception {

        mockMvc.perform(post("/care-homes/{id}/staff", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "email": "name@carehome-name.com"
                        }
                        """))
                .andExpect(status().isUnauthorized());
    }
}
