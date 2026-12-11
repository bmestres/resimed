package cat.itacademy.s05.appointmentsapp.shared.config;

import cat.itacademy.s05.appointmentsapp.shared.adapter.out.id.RandomUuidGenerator;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ApplicationConfig {

    @Bean
    IdGeneratorPort idGeneratorPort() {
        return new RandomUuidGenerator();
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
