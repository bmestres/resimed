package cat.itacademy.s05.appointmentsapp.resident.domain;

import java.util.UUID;

public record ResidentId(
        UUID value
) {
    public ResidentId {

        if(value == null) {
            throw new IllegalArgumentException("ID value must not be NULL");
        }
    }
}
