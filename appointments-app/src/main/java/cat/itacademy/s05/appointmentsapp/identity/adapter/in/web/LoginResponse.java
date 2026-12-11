package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        Instant expiresAt
) {
}
