package cat.itacademy.s05.appointmentsapp.identity.domain;

import java.util.UUID;

public record UserAccountId(
        UUID value
) {
    public UserAccountId {
        if(value == null) {
            throw new IllegalArgumentException("UserAccountId value must not be NULL");
        }
    }
}
