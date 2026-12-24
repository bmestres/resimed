package cat.itacademy.s05.appointmentsapp.carehome.domain;

import java.util.UUID;

public record CareHomeId(
        UUID value
) {
    public CareHomeId {
        if(value == null) {
            throw new IllegalArgumentException("ID Value must not be NULL");
        }
    }
}
