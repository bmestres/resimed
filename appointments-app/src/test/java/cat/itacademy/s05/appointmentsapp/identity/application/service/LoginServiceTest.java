package cat.itacademy.s05.appointmentsapp.identity.application.service;

import cat.itacademy.s05.appointmentsapp.identity.application.InvalidCredentialsException;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginCommand;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginResult;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.AccessTokenIssuerPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IssuedAccessToken;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.PasswordHasherPort;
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

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    private static final String RAW_PASSWORD = "123456789";
    private static final String PASSWORD_HASH = "PasswordHash";
    private LoginService loginService;
    private Email email;
    private LoginCommand loginCommand;

    @Mock
    private UserAccountRepository userAccountPortMock;
    @Mock
    private PasswordHasherPort passwordHasherMock;
    @Mock
    private AccessTokenIssuerPort accessTokenIssuerMock;

    private static final PasswordHash DUMMY_PASSWORD_HASH = new PasswordHash("{bcrypt}dummy");

    @BeforeEach
    void setup() {
        this.loginService = new LoginService(userAccountPortMock, passwordHasherMock, accessTokenIssuerMock, DUMMY_PASSWORD_HASH);
        this.email = new Email("email@test.org");
        this.loginCommand = new LoginCommand(this.email, RAW_PASSWORD);
    }

    private UserAccount makeUserAccount(boolean active, PasswordHash passwordHash) {
        return UserAccount.recreate(
                new UserAccountId(UUID.randomUUID()),
                this.email,
                passwordHash,
                Role.STAFF,
                active,
                Instant.parse("2026-01-01T00:00:00Z"),
                null);
    }

    @Test
    void loginWithUnknownEmailShouldThrowExceptionAndCheckDummyHash() {
        when(this.userAccountPortMock.findByEmail(any())).thenReturn(Optional.empty());
        assertThrows(InvalidCredentialsException.class, () -> this.loginService.login(this.loginCommand));
        verify(this.accessTokenIssuerMock, never()).issue(any(), any());
        verify(this.passwordHasherMock).matches(RAW_PASSWORD, DUMMY_PASSWORD_HASH);
    }

    @Test
    void loginWithInactiveAccountShouldThrowExceptionAndCheckDummyHash() {

        UserAccount inactiveAccount = makeUserAccount(false, new PasswordHash(PASSWORD_HASH));

        when(this.userAccountPortMock.findByEmail(any())).thenReturn(Optional.of(inactiveAccount));
        assertThrows(InvalidCredentialsException.class, () -> this.loginService.login(this.loginCommand));
        verify(this.passwordHasherMock).matches(RAW_PASSWORD, DUMMY_PASSWORD_HASH);
    }


    @Test
    void loginWithNullPasswordHashShouldThrowExceptionAndCheckDummyHash() {

        UserAccount activeAccount = makeUserAccount(true, null);

        when(this.userAccountPortMock.findByEmail(any())).thenReturn(Optional.of(activeAccount));
        assertThrows(InvalidCredentialsException.class, () -> this.loginService.login(this.loginCommand));
        verify(this.passwordHasherMock).matches(RAW_PASSWORD, DUMMY_PASSWORD_HASH);
    }

    @Test
    void loginWithWrongPasswordShouldThrowExceptionAndCheckRealHash() {

        PasswordHash passwordHash = new PasswordHash(PASSWORD_HASH);
        UserAccount activeAccount = makeUserAccount(true, passwordHash);

        when(this.userAccountPortMock.findByEmail(any())).thenReturn(Optional.of(activeAccount));
        assertThrows(InvalidCredentialsException.class, () -> this.loginService.login(this.loginCommand));
        verify(this.accessTokenIssuerMock, never()).issue(any(), any());
        verify(this.passwordHasherMock).matches(RAW_PASSWORD, passwordHash);
    }

    @Test
    void loginWithValidCredentialsShouldReturnIssuedToken() {

        PasswordHash passwordHash = new PasswordHash(PASSWORD_HASH);
        UserAccount activeAccount = makeUserAccount(true, passwordHash);

        when(this.userAccountPortMock.findByEmail(any())).thenReturn(Optional.of(activeAccount));

        IssuedAccessToken validToken = new IssuedAccessToken("jwtValue", Instant.parse("2026-01-01T00:00:00Z"));

        when(accessTokenIssuerMock.issue(activeAccount.getId(), activeAccount.getRole())).thenReturn(validToken);

        when(passwordHasherMock.matches(RAW_PASSWORD, passwordHash)).thenReturn(true);

        LoginResult result = loginService.login(loginCommand);

        assertEquals(validToken.value(), result.accessToken());
        assertEquals(validToken.expiresAt(), result.expiresAt());
    }
}