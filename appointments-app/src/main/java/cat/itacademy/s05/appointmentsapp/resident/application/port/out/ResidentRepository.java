package cat.itacademy.s05.appointmentsapp.resident.application.port.out;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.resident.domain.Resident;

public interface ResidentRepository {

    void save(Resident resident);

    boolean existsByCareHomeIdAndReference(CareHomeId id, String reference);
}
