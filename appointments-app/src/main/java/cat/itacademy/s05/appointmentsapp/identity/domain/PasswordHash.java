package cat.itacademy.s05.appointmentsapp.identity.domain;

public record PasswordHash(
        String value
) {
    public PasswordHash {
        if(value == null) {
            throw new IllegalArgumentException("PasswordHash value must not be NULL");
        }
        if(value.isBlank()) {
            throw new IllegalArgumentException("PasswordHash value must not be empty");
        }
    }
}
