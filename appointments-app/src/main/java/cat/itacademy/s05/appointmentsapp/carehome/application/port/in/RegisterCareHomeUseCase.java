package cat.itacademy.s05.appointmentsapp.carehome.application.port.in;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;

public interface RegisterCareHomeUseCase {
    CareHomeId register (RegisterCareHomeCommand command);
}
