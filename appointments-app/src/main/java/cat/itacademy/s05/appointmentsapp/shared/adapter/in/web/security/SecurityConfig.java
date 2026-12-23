package cat.itacademy.s05.appointmentsapp.shared.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.json.JsonMapper;

import java.util.Objects;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter,
                                            JsonMapper jsonMapper) throws Exception {

        AuthenticationEntryPoint authenticationEntryPoint = new ProblemDetailAuthenticationEntryPoint(jsonMapper);
        AccessDeniedHandler accessDeniedHandler = new ProblemDetailAccessDeniedHandler(jsonMapper);

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .sessionManagement(
                        sessionManagement -> sessionManagement
                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        authorize -> authorize
                                .requestMatchers(HttpMethod.POST, "/care-homes").hasRole(Role.ADMIN.name())
                                .requestMatchers(HttpMethod.POST, "/care-homes/*/staff").hasRole(Role.ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                                .anyRequest().denyAll())
                .oauth2ResourceServer(
                        oauth -> oauth.
                                authenticationEntryPoint(authenticationEntryPoint).
                                accessDeniedHandler(accessDeniedHandler).
                                jwt(jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        return http.build();
    }

    @Bean
    JwtDecoder jwtDecoder(OAuth2ResourceServerProperties properties) {

        var issuerUri = Objects.requireNonNull(properties.getJwt().getIssuerUri(),
                "spring.security.oauth2.resourceserver.jwt.issuer-uri must be set");

        return new SupplierJwtDecoder(()-> {var decoder = NimbusJwtDecoder
                .withIssuerLocation(issuerUri)
                .build();

        decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(
                new JwtIssuerValidator(issuerUri),
                new JwtAudienceValidator("resimed-api")));

        return decoder;
    });
    }
}
