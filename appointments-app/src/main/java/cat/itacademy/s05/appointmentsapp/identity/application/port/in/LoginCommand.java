package cat.itacademy.s05.appointmentsapp.identity.application.port.in;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;

import java.nio.charset.StandardCharsets;

public record LoginCommand(
        Email email,
        String rawPassword
) {
    private static final int BCRYPT_MAX_BYTES = 72;

    public LoginCommand {
        checkInputData(email, rawPassword);
    }

    private static void checkInputData(Email email, String rawPassword) {
        if(email == null) {
            throw new IllegalArgumentException("Email must not be NULL");
        }
        if(rawPassword == null) {
            throw new IllegalArgumentException("RawPassword must not be NULL");
        }
        if(rawPassword.isBlank()) {
            throw new IllegalArgumentException("RawPassword must not be empty");
        }

        if(rawPassword.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new IllegalArgumentException(String.format("Password length must not exceed %d bytes", BCRYPT_MAX_BYTES));
        }
    }
}
