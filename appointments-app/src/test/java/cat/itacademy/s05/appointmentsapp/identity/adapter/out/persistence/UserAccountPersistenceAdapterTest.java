package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.TestcontainersConfig;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.BeforeEach;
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
    private UserAccountRepository userAccountPersistenceAdapter;

    @Autowired
    private TestEntityManager entityManager;

    private final UUID id = UUID.randomUUID();
    private final Email email = new Email("test@email.com");
    private final String rawPasswordHash = "PasswordHash";
    private final Role role = Role.STAFF;
    private final boolean isActive = true;
    private final Instant createdAt = Instant.parse("1970-01-01T00:00:00Z");
    private UserAccountJpaEntity userAccountEntity;
    private UserAccount expectedAccount;

    @BeforeEach
    void setup() {

        this.userAccountEntity = new UserAccountJpaEntity(
                this.id,
                this.email.value(),
                this.rawPasswordHash,
                this.role,
                this.isActive,
                this.createdAt, null);

        this.entityManager.persistAndFlush(userAccountEntity);
        this.entityManager.clear();

        this.expectedAccount = UserAccount.recreate(
                new UserAccountId(this.id),
                this.email,
                new PasswordHash(this.rawPasswordHash),
                this.role,
                this.isActive,
                this.createdAt,
                null);
    }

    @Test
    void findByEmailWithExistingEmailShouldReturnStoredUserAccount() {

        var currentAccount = this.userAccountPersistenceAdapter.findByEmail(this.email);

        assertThat(currentAccount).isNotEmpty();
        assertThat(currentAccount.get()).usingRecursiveComparison().isEqualTo(expectedAccount);
    }

    @Test
    void findByEmailWithNonExistingEmailShouldReturnNothing() {

        var allegedAccount = this.userAccountPersistenceAdapter.findByEmail(new Email("unexisting@email.com"));

        assertThat(allegedAccount).isEmpty();
    }

    @Test
    void findByIdWithExistingIdShouldReturnStoredUserAccount() {

        var currentAccount = this.userAccountPersistenceAdapter.findById(new UserAccountId(this.id));

        assertThat(currentAccount).isNotEmpty();
        assertThat(currentAccount.get()).usingRecursiveComparison().isEqualTo(expectedAccount);
    }

    @Test
    void findByIdWithNonExistingIdShouldReturnNothing() {

        var nonExistentId = new UserAccountId(UUID.randomUUID());

        var currentUserAccount = this.userAccountPersistenceAdapter.findById(nonExistentId);

        assertThat(currentUserAccount).isEmpty();
    }
}