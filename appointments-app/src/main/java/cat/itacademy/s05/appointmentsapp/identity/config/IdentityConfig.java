package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security.ActiveUserJwtConverter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.keycloak.KeycloakIdentityProviderAdapter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountDao;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.RegisterUserAccountUseCase;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IdentityProviderPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.application.service.RegisterUserAccountService;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.security.oauth2.client.web.client.RequestAttributePrincipalResolver;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.client.RestClient;

import java.time.Clock;

@Configuration
public class IdentityConfig {

    @Bean
    UserAccountRepository userAccountRepository(UserAccountDao userAccountDao) {
        return new UserAccountPersistenceAdapter(userAccountDao);
    }

    @Bean
    Converter<Jwt, AbstractAuthenticationToken> activeUserJwtConverter(UserAccountRepository userAccountPort) {
        return new ActiveUserJwtConverter(userAccountPort);
    }

    @Bean
    OAuth2AuthorizedClientManager keycloakAdminClientManager(ClientRegistrationRepository clientRegistrationRepository,
                                                             OAuth2AuthorizedClientService authorizedClientService) {

        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(clientRegistrationRepository, authorizedClientService);

        manager.setAuthorizedClientProvider(
                OAuth2AuthorizedClientProviderBuilder
                        .builder()
                        .clientCredentials()
                        .build());

        return manager;
    }

    @Bean
    IdentityProviderPort identityProviderPort(OAuth2AuthorizedClientManager keycloakAdminClientManager,
                                              @Value("${resimed.keycloak.admin-url}") String adminUrl) {

        var tokenInterceptor = new OAuth2ClientHttpRequestInterceptor(keycloakAdminClientManager);

        tokenInterceptor.setClientRegistrationIdResolver(request -> "keycloak-admin");

        tokenInterceptor.setPrincipalResolver(new RequestAttributePrincipalResolver());

        var restClient = RestClient.builder()
                .baseUrl(adminUrl)
                .requestInterceptor(tokenInterceptor)
                .build();

        return new KeycloakIdentityProviderAdapter(restClient);
    }

    @Bean
    RegisterUserAccountUseCase registerUserAccountUseCase(UserAccountRepository userAccountRepository,
                                                          IdentityProviderPort identityProvider,
                                                          IdGeneratorPort idGenerator,
                                                          Clock clock) {

        return new RegisterUserAccountService(userAccountRepository, identityProvider, idGenerator, clock);
    }
}




