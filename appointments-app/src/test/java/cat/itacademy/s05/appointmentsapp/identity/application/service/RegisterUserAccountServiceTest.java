package cat.itacademy.s05.appointmentsapp.identity.application.service;

import cat.itacademy.s05.appointmentsapp.identity.application.EmailAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.RegisterUserAccountUseCase;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IdentityProviderPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserAccountServiceTest {

    @Mock
    UserAccountRepository repository;

    @Mock
    IdentityProviderPort identityProvider;

    @Mock
    IdGeneratorPort idGenerator;

    private static final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    private RegisterUserAccountUseCase registerUserAccountService;

    @BeforeEach
    void setup() {
        registerUserAccountService = new RegisterUserAccountService(
                repository,
                identityProvider,
                idGenerator,
                clock
        );
    }

    @Test
    void registerShouldSaveAnActiveAccountAndSendEmail() {

        Email validEmail = new Email("email@resimed.com");
        Role validRole = Role.STAFF;
        KeycloakUserId keycloakUserId = new KeycloakUserId("id-123");
        UUID id = UUID.randomUUID();

        when(repository.findByEmail(validEmail)).thenReturn(Optional.empty());
        when(identityProvider.createAccount(validEmail)).thenReturn(keycloakUserId);
        when(idGenerator.generate()).thenReturn(id);

        var currentUserAccountId = registerUserAccountService.register(validEmail, validRole);

        assertThat(currentUserAccountId).isEqualTo(new UserAccountId(id));
        verify(repository).save(any());
        verify(identityProvider).sendAccountSetupEmail(keycloakUserId);
    }

    @Test
    void registerShouldRejectExistingEmail() {

        Email existingEmail = new Email("email@resimed.com");
        Role validRole = Role.STAFF;
        KeycloakUserId keycloakUserId = new KeycloakUserId("id-123");
        UUID idValue = UUID.randomUUID();

        var existingAccount = UserAccount.create(new UserAccountId(idValue),
                keycloakUserId,
                existingEmail,
                validRole,
                Instant.parse("2026-01-01T00:00:00Z"));

        when(repository.findByEmail(existingEmail)).thenReturn(Optional.of(existingAccount));

        assertThrows(EmailAlreadyExistsException.class,
                ()-> registerUserAccountService.register(existingEmail, validRole));

        verifyNoInteractions(identityProvider);
    }

    @Test
    void registerShouldRejectExistingKeycloakEmail() {

        Email existingEmail = new Email("email@resimed.com");
        Role validRole = Role.STAFF;

        when(repository.findByEmail(existingEmail)).thenReturn(Optional.empty());
        when(identityProvider.createAccount(existingEmail)).thenThrow(new EmailAlreadyExistsException());

        assertThrows(
                EmailAlreadyExistsException.class,
                ()-> registerUserAccountService.register(existingEmail, validRole)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void registerShouldDeleteKeycloakAccountWhenSaveFails() {

        Email validEmail = new Email("email@resimed.com");
        Role validRole = Role.STAFF;
        KeycloakUserId keycloakUserId = new KeycloakUserId("id-123");
        UUID id = UUID.randomUUID();

        when(repository.findByEmail(validEmail)).thenReturn(Optional.empty());
        when(identityProvider.createAccount(validEmail)).thenReturn(keycloakUserId);
        when(idGenerator.generate()).thenReturn(id);
        doThrow(new RuntimeException("DB fail")).when(repository).save(any());

        assertThrows(RuntimeException.class, ()-> registerUserAccountService.register(validEmail, validRole));

        verify(identityProvider).deleteUserAccount(keycloakUserId);
        verify(identityProvider, never()).sendAccountSetupEmail(keycloakUserId);
    }
}