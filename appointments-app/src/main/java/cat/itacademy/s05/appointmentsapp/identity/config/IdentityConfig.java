package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security.ActiveUserJwtConverter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security.UserAccountDetailsService;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountDao;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.security.JwtAccessTokenIssuer;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.security.PasswordHasherAdapter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.security.RoleClaimTokenCustomizer;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginUseCase;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.AccessTokenIssuerPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.PasswordHasherPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.application.service.LoginService;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import cat.itacademy.s05.appointmentsapp.shared.adapter.in.web.security.JwtProperties;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;

@Configuration
public class IdentityConfig {

    @Bean
    UserAccountRepository userAccountPort(UserAccountDao userAccountDao) {
        return new UserAccountPersistenceAdapter(userAccountDao);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new DelegatingPasswordEncoder("bcrypt", Map.of("bcrypt", new BCryptPasswordEncoder(12)));
    }

    @Bean
    PasswordHasherPort passwordHasherPort(PasswordEncoder passwordEncoder) {
        return new PasswordHasherAdapter(passwordEncoder);
    }

    @Bean
    AccessTokenIssuerPort accessTokenIssuerPort(JwtProperties jwtProperties, Clock clock, IdGeneratorPort idGeneratorPort) {

        var jwtEncoder = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(jwtProperties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                .build();

        return new JwtAccessTokenIssuer(jwtEncoder, clock, idGeneratorPort);
    }

    @Bean
    LoginUseCase loginUseCase(UserAccountRepository userAccountPort,
                              PasswordHasherPort passwordHasher,
                              AccessTokenIssuerPort accessTokenIssuer,
                              PasswordEncoder passwordEncoder) {
        return new LoginService(userAccountPort, passwordHasher, accessTokenIssuer, new PasswordHash(
                passwordEncoder.encode(UUID.randomUUID().toString())
        ));
    }

    @Bean
    Converter<Jwt, AbstractAuthenticationToken> activeUserJwtConverter(UserAccountRepository userAccountPort) {
        return new ActiveUserJwtConverter(userAccountPort);
    }

    @Bean
    UserDetailsService userDetailsService(UserAccountRepository userAccountRepository) {
        return new UserAccountDetailsService(userAccountRepository);
    }

    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> roleClaimTokenCustomizer() {
        return new RoleClaimTokenCustomizer();
    }
}

