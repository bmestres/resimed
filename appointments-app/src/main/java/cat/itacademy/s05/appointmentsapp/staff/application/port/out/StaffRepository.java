package cat.itacademy.s05.appointmentsapp.staff.application.port.out;

import cat.itacademy.s05.appointmentsapp.staff.domain.Staff;

public interface StaffRepository {
    void save(Staff staff);
}
