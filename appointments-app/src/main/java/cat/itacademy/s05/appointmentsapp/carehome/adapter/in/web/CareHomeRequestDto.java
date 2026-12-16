package cat.itacademy.s05.appointmentsapp.carehome.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CareHomeRequestDto(
        @NotBlank
        @Size(max = 100)
        String name
) { }
