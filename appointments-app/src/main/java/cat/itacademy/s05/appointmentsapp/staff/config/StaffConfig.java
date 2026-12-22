package cat.itacademy.s05.appointmentsapp.staff.config;

import cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence.StaffDao;
import cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence.StaffPersistenceAdapter;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StaffConfig {

    @Bean
    StaffRepository staffRepository(StaffDao staffDao) {
        return new StaffPersistenceAdapter(staffDao);
    }
}
