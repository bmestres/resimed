package cat.itacademy.s05.appointmentsapp.identity.application.port.out;

import java.time.Instant;

public record IssuedAccessToken(
        String value,
        Instant expiresAt
) {
}
