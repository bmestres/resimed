package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security.ActiveUserJwtConverter;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountDao;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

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
}

