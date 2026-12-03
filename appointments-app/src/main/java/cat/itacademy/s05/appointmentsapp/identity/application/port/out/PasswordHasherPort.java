package cat.itacademy.s05.appointmentsapp.identity.application.port.out;

import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;

public interface PasswordHasherPort {
    boolean matches(String rawPassword, PasswordHash passwordHash);
}
