package cat.itacademy.s05.appointmentsapp.identity.adapter.out.keycloak;

public record KeycloakUserRepresentation(
        String username,
        String email,
        boolean enabled
) {
}
