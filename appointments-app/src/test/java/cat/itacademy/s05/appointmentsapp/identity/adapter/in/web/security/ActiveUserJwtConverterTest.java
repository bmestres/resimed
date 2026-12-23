package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActiveUserJwtConverterTest {

    @Mock
    private UserAccountRepository userAccountRepositoryMock;

    private Converter<Jwt, AbstractAuthenticationToken> converter;
    private final UserAccountId id = new UserAccountId(UUID.randomUUID());
    private final KeycloakUserId keycloakUserId = new KeycloakUserId(UUID.randomUUID().toString());

    @BeforeEach
    void setup() {
        this.converter = new ActiveUserJwtConverter(userAccountRepositoryMock);
    }

    @Test
    void convertWithActiveUserShouldUseRoleFromDatabase() {

        when(userAccountRepositoryMock.findByKeycloakUserId(this.keycloakUserId))
                .thenReturn(Optional.of(makeUserAccount(true)));

        var currentToken = this.converter.convert(makeJwt(this.keycloakUserId.value()));

        assertThat(currentToken.getAuthorities())
                .extracting(grantedAuthority -> grantedAuthority.getAuthority())
                .containsExactly("ROLE_STAFF");
    }

    @Test
    void convertWithNonExistentUserShouldThrowException() {

        when(userAccountRepositoryMock.findByKeycloakUserId(this.keycloakUserId)).thenReturn(Optional.empty());

        assertThrows(InvalidBearerTokenException.class, ()-> this.converter.convert(makeJwt(this.keycloakUserId.value())));
    }

    @Test
    void convertWithInactiveAccountShouldThrowException() {

        when(userAccountRepositoryMock.findByKeycloakUserId(this.keycloakUserId)).thenReturn(Optional.of(makeUserAccount(false)));

        assertThrows(InvalidBearerTokenException.class, ()-> this.converter.convert(makeJwt(this.keycloakUserId.value())));
    }

    @Test
    void convertShouldIgnoreRoleClaimToken() {

        var jwt = makeJwt(this.keycloakUserId.value());

        when(userAccountRepositoryMock.findByKeycloakUserId(this.keycloakUserId))
                .thenReturn(Optional.of(makeUserAccount(true)));

        var currentToken = this.converter.convert(jwt);

        assertThat(currentToken.getAuthorities())
                .extracting(grantedAuthority -> grantedAuthority.getAuthority())
                .containsExactly("ROLE_STAFF");
    }

    @Test
    void convertShouldUseAppUserIdAsPrincipalName() {

        var jwt = makeJwt(this.keycloakUserId.value());

        when(userAccountRepositoryMock.findByKeycloakUserId(this.keycloakUserId))
                .thenReturn(Optional.of(makeUserAccount(true)));

        var currentToken = this.converter.convert(jwt);

        assertThat(currentToken.getName()).isEqualTo(this.id.value().toString());
    }

    @Test
    void convertWithoutSubjectShouldThrowExceptionAndNotSearchForUser() {

        var jwt = makeJwt(null);

        assertThrows(InvalidBearerTokenException.class, ()-> this.converter.convert(jwt));
        verifyNoInteractions(userAccountRepositoryMock);
    }

    @Test
    void convertWithBlankSubjectShouldThrowExceptionAndNotSearchForUser() {

        var jwt = makeJwt("  ");

        assertThrows(InvalidBearerTokenException.class, ()-> this.converter.convert(jwt));
        verifyNoInteractions(userAccountRepositoryMock);
    }

    private UserAccount makeUserAccount(boolean isActive) {
        return UserAccount.recreate(
                this.id,
                new Email("valid@email.com"),
                null,
                Role.STAFF,
                isActive,
                Instant.parse("2026-01-01T00:00:00Z"),
                this.keycloakUserId);
    }

    private Jwt makeJwt(String subject) {
        return Jwt
                .withTokenValue("token")
                .header("name", "value")
                .subject(subject)
                .build();
    }
}