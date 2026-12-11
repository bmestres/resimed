package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@Import({TestcontainersConfig.class, UserAccountPersistenceAdapter.class })
@ActiveProfiles("test")
class UserAccountPersistenceAdapterTest {

    @Autowired
    private UserAccountPersistenceAdapter userAccountPersistenceAdapter;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByEmailWithExistingEmailShouldReturnStoredUserAccount() {

        var id = UUID.randomUUID();
        var email = new Email("test@email.com");
        var rawPasswordHash = "PasswordHash";
        var role = Role.STAFF;
        var isActive = true;
        var createdAt = Instant.parse("1970-01-01T00:00:00Z");

        var userAccountEntity = new UserAccountJpaEntity(
                id,
                email.value(),
                rawPasswordHash,
                role,
                isActive,
                createdAt
        );

        entityManager.persistAndFlush(userAccountEntity);
        entityManager.clear();

        var expectedAccount = UserAccount.recreate(
                new UserAccountId(id),
                email,
                new PasswordHash(rawPasswordHash),
                role,
                isActive,
                createdAt
        );

        var allegedAccount = userAccountPersistenceAdapter.findByEmail(email);

        assertThat(allegedAccount.get()).usingRecursiveComparison().isEqualTo(expectedAccount);
    }

    @Test
    void findEmailWithUnexistingEmailShouldReturnNothing() {

        var id = UUID.randomUUID();
        var email = new Email("test@email.com");
        var rawPasswordHash = "PasswordHash";
        var role = Role.STAFF;
        var isActive = true;
        var createdAt = Instant.parse("1970-01-01T00:00:00Z");

        var userAccountEntity = new UserAccountJpaEntity(
                id,
                email.value(),
                rawPasswordHash,
                role,
                isActive,
                createdAt
        );

        entityManager.persistAndFlush(userAccountEntity);
        entityManager.clear();

        var allegedAccount = userAccountPersistenceAdapter.findByEmail(new Email("unexisting@email.com"));

        assertThat(allegedAccount).isEmpty();
    }
}