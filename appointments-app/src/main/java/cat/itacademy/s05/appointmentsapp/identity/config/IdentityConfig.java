package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security.ActiveUserJwtConverter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.keycloak.KeycloakIdentityProviderAdapter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountDao;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IdentityProviderPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.security.oauth2.client.web.client.RequestAttributePrincipalResolver;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.client.RestClient;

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

        tokenInterceptor.setClientRegistrationIdResolver(request-> "keycloak-admin");

        tokenInterceptor.setPrincipalResolver(new RequestAttributePrincipalResolver());

        var restClient = RestClient.builder()
                .baseUrl(adminUrl)
                        .requestInterceptor(tokenInterceptor)
                        .build();

        return new KeycloakIdentityProviderAdapter(restClient);
    }
}

