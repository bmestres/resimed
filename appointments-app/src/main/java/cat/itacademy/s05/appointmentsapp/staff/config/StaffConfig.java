package cat.itacademy.s05.appointmentsapp.staff.config;

import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.RegisterUserAccountUseCase;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence.StaffDao;
import cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence.StaffPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffRepository;
import cat.itacademy.s05.appointmentsapp.staff.application.service.RegisterStaffService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class StaffConfig {

    @Bean
    StaffRepository staffRepository(StaffDao staffDao) {
        return new StaffPersistenceAdapter(staffDao);
    }

    @Bean
    RegisterStaffUseCase registerStaffUseCase(StaffRepository staffRepository,
                                              CareHomeRepository careHomeRepository,
                                              RegisterUserAccountUseCase registerUserAccount,
                                              Clock clock,
                                              IdGeneratorPort idGenerator) {
        return new RegisterStaffService(staffRepository, careHomeRepository, registerUserAccount, clock, idGenerator);
    }
}
