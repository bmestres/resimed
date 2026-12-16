package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(
        @NotBlank
        @Email(regexp =  ".+@.+\\..+")
        String email,
        @NotBlank
        @Size(max = 72)
        String password
) { }
