package cat.itacademy.s05.appointmentsapp.staff.application.port.in;

import cat.itacademy.s05.appointmentsapp.staff.domain.StaffId;

public interface RegisterStaffUseCase {

    StaffId register(RegisterStaffCommand registerStaffCommand);
}
