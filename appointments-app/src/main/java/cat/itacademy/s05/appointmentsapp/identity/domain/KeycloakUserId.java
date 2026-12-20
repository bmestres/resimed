package cat.itacademy.s05.appointmentsapp.identity.domain;

public record KeycloakUserId(
        String value
) {
    private static final int ID_MAX_LENGTH = 255;

    public KeycloakUserId {
        if(value == null) {
            throw new IllegalArgumentException("Value must not be NULL");
        }
        if(value.isBlank()) {
            throw new IllegalArgumentException("Value must not be empty");
        }
        if(value.length() > ID_MAX_LENGTH) {
            throw new IllegalArgumentException("Value must have a 255 maximum length");
        }
    }
}
