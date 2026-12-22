package cat.itacademy.s05.appointmentsapp.staff.domain;

import java.util.UUID;

public record StaffId(
        UUID value
) {
    public StaffId {
        if(value == null) {
            throw new IllegalArgumentException("Value must not be NULL");
        }
    }
}
