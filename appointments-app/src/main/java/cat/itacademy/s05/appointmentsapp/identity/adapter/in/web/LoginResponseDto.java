package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web;

import java.time.Instant;

public record LoginResponseDto(
        String accessToken,
        Instant expiresAt
) {
}
