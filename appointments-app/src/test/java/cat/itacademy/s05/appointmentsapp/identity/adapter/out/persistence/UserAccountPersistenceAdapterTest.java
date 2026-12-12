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

    private final UUID id = UUID.randomUUID();
    private final Email email = new Email("test@email.com");
    private final String rawPasswordHash = "PasswordHash";
    private final Role role = Role.STAFF;
    private final boolean isActive = true;
    private final Instant createdAt = Instant.parse("1970-01-01T00:00:00Z");

    @Test
    void findByEmailWithExistingEmailShouldReturnStoredUserAccount() {

        var userAccountEntity = new UserAccountJpaEntity(
                this.id,
                this.email.value(),
                this.rawPasswordHash,
                this.role,
                this.isActive,
                this.createdAt);

        this.entityManager.persistAndFlush(userAccountEntity);
        this.entityManager.clear();

        var expectedAccount = UserAccount.recreate(
                new UserAccountId(id),
                this.email,
                new PasswordHash(this.rawPasswordHash),
                this.role,
                this.isActive,
                this.createdAt
        );

        var currentAccount = this.userAccountPersistenceAdapter.findByEmail(this.email);

        assertThat(currentAccount).isNotEmpty();
        assertThat(currentAccount.get()).usingRecursiveComparison().isEqualTo(expectedAccount);
    }

    @Test
    void findEmailWithNonExistingEmailShouldReturnNothing() {

        var userAccountEntity = new UserAccountJpaEntity(
                this.id,
                this.email.value(),
                this.rawPasswordHash,
                this.role,
                this.isActive,
                this.createdAt
        );
        this.entityManager.persistAndFlush(userAccountEntity);
        this.entityManager.clear();

        var allegedAccount = this.userAccountPersistenceAdapter.findByEmail(new Email("unexisting@email.com"));

        assertThat(allegedAccount).isEmpty();
    }

    @Test
    void findByIdWithExistingIdShouldReturnStoredUserAccount() {

        var userAccountEntity = new UserAccountJpaEntity(
                this.id,
                this.email.value(),
                this.rawPasswordHash,
                this.role,
                this.isActive,
                this.createdAt
        );

        this.entityManager.persistAndFlush(userAccountEntity);
        this.entityManager.clear();

        var currentAccount = this.userAccountPersistenceAdapter.findById(new UserAccountId(this.id));

        var expectedAccount = UserAccount.recreate(
                new UserAccountId(id),
                this.email,
                new PasswordHash(this.rawPasswordHash),
                this.role,
                this.isActive,
                this.createdAt
        );

        assertThat(currentAccount).isNotEmpty();
        assertThat(currentAccount.get()).usingRecursiveComparison().isEqualTo(expectedAccount);
    }
    
    @Test
    void findByIdWithNonExistingIdShouldReturnNothing() {

        var userAccountEntity = new UserAccountJpaEntity(
                this.id,
                this.email.value(),
                this.rawPasswordHash,
                this.role,
                this.isActive,
                this.createdAt
        );

        this.entityManager.persistAndFlush(userAccountEntity);
        this.entityManager.clear();

        var nonExistentId = new UserAccountId(UUID.randomUUID());

        var currentUserAccount = this.userAccountPersistenceAdapter.findById(nonExistentId);

        assertThat(currentUserAccount).isEmpty();
    }
}