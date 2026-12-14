package cat.itacademy.s05.appointmentsapp.carehome.config;

import cat.itacademy.s05.appointmentsapp.carehome.adapter.out.persistence.CareHomeDao;
import cat.itacademy.s05.appointmentsapp.carehome.adapter.out.persistence.CareHomePersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeCommand;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.carehome.application.service.RegisterCareHomeService;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class CareHomeConfig {

    @Bean
    CareHomeRepository careHomeRepository(CareHomeDao dao) {
        return new CareHomePersistenceAdapter(dao);
    }

    @Bean
    RegisterCareHomeUseCase registerCareHomeUseCase(CareHomeRepository repository, IdGeneratorPort idGenerator, Clock clock) {
        return new RegisterCareHomeService(repository, idGenerator, clock);
    }
}
