package cat.itacademy.s05.appointmentsapp.identity.domain;

import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAccountTest {
    private final Instant testCreatedAt = Instant.parse("1970-01-01T00:00:00Z");
    private final Role testRole = Role.REFERENT;
    private final PasswordHash testPasswordHash = new PasswordHash("testPasswordHash");
    private final Email testEmail = new Email("test@email.com");
    private final UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
    private final KeycloakUserId keycloakUserId = new KeycloakUserId("KeycloakUserId");

    @Test
    void createShouldReturnExpectedInstance() {

        UserAccount testUserAccount = UserAccount.create(testUserAccountId, keycloakUserId, testEmail, testRole, testCreatedAt);

        UserAccount expectedUserAccount = UserAccount.recreate(testUserAccountId, testEmail,
                null, testRole, false, testCreatedAt, keycloakUserId);

        assertThat(testUserAccount).usingRecursiveComparison().isEqualTo(expectedUserAccount);
    }

    @Test
    void recreateShouldReturnExpectedInstance() {

        UserAccount testUserAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, true, testCreatedAt, null);

        assertThat(testUserAccount.getId()).isEqualTo(testUserAccountId);
        assertThat(testUserAccount.getEmail()).isEqualTo(testEmail);
        assertThat(testUserAccount.getPasswordHash()).isEqualTo(Optional.of(testPasswordHash));
        assertThat(testUserAccount.getRole()).isEqualTo(testRole);
        assertTrue(testUserAccount.isActive());
        assertThat(testUserAccount.getCreatedAt()).isEqualTo(testCreatedAt);
    }

    @Test
    void canLogInReturnsFalseIfInactiveAndNullPasswordHash() {

        UserAccount inactiveAndNoPasswordAccount = UserAccount.create(testUserAccountId, keycloakUserId, testEmail, testRole, testCreatedAt);

        assertFalse(inactiveAndNoPasswordAccount.canLogIn());
    }

    @Test
    void canLogInReturnsFalseIfInactive() {

        UserAccount inactiveAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, false, testCreatedAt, null);

        assertFalse(inactiveAccount.canLogIn());
    }

    @Test
    void canLogInReturnsFalseIfNoPassword() {

        UserAccount noPasswordAccount = UserAccount.recreate(testUserAccountId, testEmail, null,
                testRole, true, testCreatedAt, null);

        assertFalse(noPasswordAccount.canLogIn());
    }

    @Test
    void canLogInReturnsTrueIfActiveAndPasswordHash() {

        UserAccount allowedToLogInAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, true, testCreatedAt, null);

        assertTrue(allowedToLogInAccount.canLogIn());
    }
}