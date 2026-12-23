package cat.itacademy.s05.appointmentsapp.staff.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaffRequestDto(
        @NotBlank
        @Size(max = 254)
        String email
) {
}
