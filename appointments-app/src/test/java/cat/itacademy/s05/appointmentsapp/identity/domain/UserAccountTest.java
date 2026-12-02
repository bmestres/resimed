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

    @Test
    void createShouldReturnExpectedInstance() {

        UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
        Email testEmail = new Email("test@email.com");
        Role testRole = Role.REFERENT;
        Instant testCreatedAt = Instant.now();

        UserAccount testUserAccount = UserAccount.create(testUserAccountId, testEmail, testRole, testCreatedAt);

        UserAccount expectedUserAccount = UserAccount.recreate(testUserAccountId, testEmail,
                null, testRole, false, testCreatedAt);

        assertThat(testUserAccount).usingRecursiveComparison().isEqualTo(expectedUserAccount);
    }

    @Test
    void recreateShouldReturnExpectedInstance() {

        UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
        Email testEmail = new Email("test@email.com");
        PasswordHash testPasswordHash = new PasswordHash("testPasswordHash");
        Role testRole = Role.REFERENT;
        boolean testActive = true;
        Instant testCreatedAt = Instant.now();

        UserAccount testUserAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, testActive, testCreatedAt);

        assertThat(testUserAccount.getId()).isEqualTo(testUserAccountId);
        assertThat(testUserAccount.getEmail()).isEqualTo(testEmail);
        assertThat(testUserAccount.getPasswordHash()).isEqualTo(Optional.of(testPasswordHash));
        assertThat(testUserAccount.getRole()).isEqualTo(testRole);
        assertTrue(testUserAccount.isActive());
        assertThat(testUserAccount.getCreatedAt()).isEqualTo(testCreatedAt);
    }

    @Test
    void canLogInReturnsFalseIfInactiveAndNullPasswordHash() {

        UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
        Email testEmail = new Email("test@email.com");
        Role testRole = Role.REFERENT;
        Instant testCreatedAt = Instant.now();

        UserAccount inactiveAndNoPasswordAccount = UserAccount.create(testUserAccountId, testEmail, testRole, testCreatedAt);

        assertFalse(inactiveAndNoPasswordAccount.canLogIn());
    }

    @Test
    void canLogInReturnsFalseIfInactive() {
        UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
        Email testEmail = new Email("test@email.com");
        Role testRole = Role.REFERENT;
        Instant testCreatedAt = Instant.now();

        PasswordHash testPasswordHash = new PasswordHash("PasswordHashTest");

        UserAccount inactiveAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, false, testCreatedAt);

        assertFalse(inactiveAccount.canLogIn());
    }

    @Test
    void canLogInReturnsFalseIfNoPassword() {

        UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
        Email testEmail = new Email("test@email.com");
        Role testRole = Role.REFERENT;
        Instant testCreatedAt = Instant.now();

        UserAccount noPasswordAccount = UserAccount.recreate(testUserAccountId, testEmail, null,
                testRole, true, testCreatedAt);

        assertFalse(noPasswordAccount.canLogIn());
    }

    @Test
    void canLogInReturnsTrueIfActiveAndPasswordHash() {

        UserAccountId testUserAccountId = new UserAccountId(UUID.randomUUID());
        Email testEmail = new Email("test@email.com");
        Role testRole = Role.REFERENT;
        Instant testCreatedAt = Instant.now();

        PasswordHash testPasswordHash = new PasswordHash("PasswordHashTest");

        UserAccount allowedToLogInAccount = UserAccount.recreate(testUserAccountId, testEmail, testPasswordHash,
                testRole, true, testCreatedAt);

        assertTrue(allowedToLogInAccount.canLogIn());
    }
}