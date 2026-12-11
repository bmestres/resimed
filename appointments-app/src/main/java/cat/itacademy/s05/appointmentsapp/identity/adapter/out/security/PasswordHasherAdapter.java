package cat.itacademy.s05.appointmentsapp.identity.adapter.out.security;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.PasswordHasherPort;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordHasherAdapter implements PasswordHasherPort {

    private final PasswordEncoder passwordEncoder;

    public PasswordHasherAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash passwordHash) {
        return this.passwordEncoder.matches(rawPassword, passwordHash.value());
    }
}
