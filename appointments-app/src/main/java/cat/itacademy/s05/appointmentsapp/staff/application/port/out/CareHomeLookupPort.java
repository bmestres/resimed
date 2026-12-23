package cat.itacademy.s05.appointmentsapp.staff.application.port.out;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;

public interface CareHomeLookupPort {
    boolean exists(CareHomeId careHomeId);

}
