package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.shared.adapter.in.web.security.JwtProperties;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;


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

    @Bean
    JWKSource<SecurityContext> jwkSource(JwtProperties properties) {

        var rsaPrivateKey = RsaKeyConverters.pkcs8().convert(
                new ByteArrayInputStream(properties.privateKey().getBytes(StandardCharsets.UTF_8))
        );

        var rsaPublicKey = RsaKeyConverters.x509().convert(
                new ByteArrayInputStream(properties.publicKey().getBytes(StandardCharsets.UTF_8))
        );

        var rsaKey = new RSAKey.Builder(rsaPublicKey).privateKey(rsaPrivateKey).keyID(properties.keyId()).build();
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }
}

