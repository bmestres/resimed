package cat.itacademy.s05.appointmentsapp.identity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

@Configuration
public class AuthorizationServerConfig {

    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerEndpointsSecurity(HttpSecurity http) {

        return http.oauth2AuthorizationServer(
                        authorizationServer -> http.securityMatcher(authorizationServer.getEndpointsMatcher()))
                .authorizeHttpRequests(authorizationManager -> authorizationManager.anyRequest().authenticated())
                .exceptionHandling(configurer -> configurer.defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain loginPageSecurity(HttpSecurity http) {

        return http.securityMatcher("/login")
                .authorizeHttpRequests(requestMatcherRegistry-> requestMatcherRegistry.anyRequest().permitAll())
                .formLogin(Customizer.withDefaults())
                .build();
        }
    }

