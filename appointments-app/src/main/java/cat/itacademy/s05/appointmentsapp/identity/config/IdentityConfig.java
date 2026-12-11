package cat.itacademy.s05.appointmentsapp.identity.config;

import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountJpaRepository;
import cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence.UserAccountPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdentityConfig {

    @Bean
    UserAccountPort userAccountPort(UserAccountJpaRepository userAccountJpaRepository) {
        return new UserAccountPersistenceAdapter(userAccountJpaRepository);
    }
}
