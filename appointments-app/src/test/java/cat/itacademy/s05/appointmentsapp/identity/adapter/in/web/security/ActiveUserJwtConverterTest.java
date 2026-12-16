package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActiveUserJwtConverterTest {

    @Mock
    private UserAccountRepository userAccountPortMock;

    private ActiveUserJwtConverter converter;
    private final UserAccountId id = new UserAccountId(UUID.randomUUID());
    private final Role role = Role.STAFF;

    @BeforeEach
    void setup() {
        this.converter = new ActiveUserJwtConverter(userAccountPortMock);
    }

    @Test
    void convertWithActiveUserAndMatchingRoleShouldReturnExpectedAuthorities() {

        var userAccount = makeUserAccount(true);

        when(userAccountPortMock.findById(this.id)).thenReturn(Optional.of(userAccount));

        var currentToken = this.converter.convert(makeJwt());

        assertThat(currentToken.getAuthorities()).hasSize(1);

        var authority = currentToken
                .getAuthorities()
                .stream()
                .findFirst();

        assertThat(authority).isPresent();

        assertThat(authority.get().getAuthority()).isEqualTo("ROLE_STAFF");
    }

    @Test
    void convertWithNonExistentUserShouldThrowException() {

        when(userAccountPortMock.findById(this.id)).thenReturn(Optional.empty());

        assertThrows(InvalidBearerTokenException.class, ()-> this.converter.convert(makeJwt()));
    }

    @Test
    void convertWithInactiveAccountShouldThrowException() {

        when(userAccountPortMock.findById(this.id)).thenReturn(Optional.of(makeUserAccount(false)));

        assertThrows(InvalidBearerTokenException.class, ()-> this.converter.convert(makeJwt()));

    }

    private UserAccount makeUserAccount(boolean isActive) {
        return UserAccount.recreate(
                this.id,
                new Email("valid@email.com"),
                new PasswordHash("PasswordHash"),
                this.role,
                isActive,
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }

    private Jwt makeJwt() {
        return Jwt
                .withTokenValue("token")
                .header("name", "value")
                .subject(String.format("%s", this.id.value()))
                .claim("role", this.role.name())
                .build();
    }
}