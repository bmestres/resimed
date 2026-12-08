package cat.itacademy.s05.appointmentsapp.identity.application.port.in;

import java.time.Instant;

public record LoginResult(
        String accessToken,
        Instant expiresAt) {
}
