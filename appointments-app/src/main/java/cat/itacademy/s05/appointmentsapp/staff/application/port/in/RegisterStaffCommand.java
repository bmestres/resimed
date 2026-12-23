package cat.itacademy.s05.appointmentsapp.staff.application.port.in;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;

public record RegisterStaffCommand(
        CareHomeId careHomeId,
        Email email
) {
}
