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

    @Test
    void createShouldReturnExpectedInstance() {

        UserAccount testUserAccount = UserAccount.create(testUserAccountId, testEmail, testRole, testCreatedAt);

        UserAccount expectedUserAccount = UserAccount.recreate(testUserAccountId, testEmail,
                null, testRole, false, testCreatedAt);

        assertThat(testUserAccount).usingRecursiveComparison().isEqualTo(expectedUserAccount);
    }

    @Test
    void recreateShouldReturnExpectedInstance() {

        UserAccount testUserAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, true, testCreatedAt);

        assertThat(testUserAccount.getId()).isEqualTo(testUserAccountId);
        assertThat(testUserAccount.getEmail()).isEqualTo(testEmail);
        assertThat(testUserAccount.getPasswordHash()).isEqualTo(Optional.of(testPasswordHash));
        assertThat(testUserAccount.getRole()).isEqualTo(testRole);
        assertTrue(testUserAccount.isActive());
        assertThat(testUserAccount.getCreatedAt()).isEqualTo(testCreatedAt);
    }

    @Test
    void canLogInReturnsFalseIfInactiveAndNullPasswordHash() {

        UserAccount inactiveAndNoPasswordAccount = UserAccount.create(testUserAccountId, testEmail, testRole, testCreatedAt);

        assertFalse(inactiveAndNoPasswordAccount.canLogIn());
    }

    @Test
    void canLogInReturnsFalseIfInactive() {

        UserAccount inactiveAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, false, testCreatedAt);

        assertFalse(inactiveAccount.canLogIn());
    }

    @Test
    void canLogInReturnsFalseIfNoPassword() {

        UserAccount noPasswordAccount = UserAccount.recreate(testUserAccountId, testEmail, null,
                testRole, true, testCreatedAt);

        assertFalse(noPasswordAccount.canLogIn());
    }

    @Test
    void canLogInReturnsTrueIfActiveAndPasswordHash() {

        UserAccount allowedToLogInAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, true, testCreatedAt);

        assertTrue(allowedToLogInAccount.canLogIn());
    }

    @Test
    void canAuthenticateAsShouldReturnTrueWithActiveAccountAndMatchingRoles() {

        var canAuthenticateAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash, testRole, true, testCreatedAt);

        assertTrue(canAuthenticateAccount.canAuthenticateAs(testRole));
    }

    @Test
    void canAuthenticateAsShouldReturnFalseWithNonMatchingRole() {

        var canAuthenticateAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash, testRole, true, testCreatedAt);

        var nonMatchingRole = Role.STAFF;

        assertFalse(canAuthenticateAccount.canAuthenticateAs(nonMatchingRole));
    }

    @Test
    void canAuthenticateShouldReturnFalseWithInactiveAccountAndMatchingRoles() {

        UserAccount inactiveAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, false, testCreatedAt);

        assertFalse(inactiveAccount.canAuthenticateAs(this.testRole));
    }
}