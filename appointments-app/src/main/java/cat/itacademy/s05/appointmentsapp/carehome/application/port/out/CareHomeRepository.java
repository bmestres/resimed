package cat.itacademy.s05.appointmentsapp.carehome.application.port.out;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHome;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;

public interface CareHomeRepository {

    void save(CareHome careHome);

    boolean existsByName(String name);

    boolean existsById(CareHomeId id);
}
