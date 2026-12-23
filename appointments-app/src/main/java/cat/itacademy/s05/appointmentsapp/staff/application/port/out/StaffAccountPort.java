package cat.itacademy.s05.appointmentsapp.staff.application.port.out;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;

public interface StaffAccountPort {
    UserAccountId registerAccount(Email email);
}
