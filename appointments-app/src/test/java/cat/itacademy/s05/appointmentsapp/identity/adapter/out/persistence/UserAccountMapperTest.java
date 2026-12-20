package cat.itacademy.s05.appointmentsapp.identity.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserAccountMapperTest {

    @Test
    void toDomainShouldCreateExpectedUserAccount() {

        UUID idValue = UUID.randomUUID();
        Instant createdAtValue = Instant.parse("2021-02-09T11:19:42.120Z");
        String emailValue = "test@email.com";
        String passwordHashValue = "passwordHashTest";
        Role roleValue = Role.ADMIN;

        UserAccountJpaEntity sourceUserEntity = new UserAccountJpaEntity(
                idValue, emailValue, passwordHashValue,
                roleValue, true, createdAtValue, null);

        var expectedUserAccount = UserAccount.recreate(
                new UserAccountId(idValue),
                new Email(emailValue),
                new PasswordHash(passwordHashValue),
                roleValue,
                true,
                createdAtValue,
                null);

        assertThat(UserAccountMapper.toDomain(sourceUserEntity)).usingRecursiveComparison().isEqualTo(expectedUserAccount);
    }

    @Test
    void toDomainWithNullPasswordHashValueShouldCreateAccountWithNullPasswordHash() {

        UUID idValue = UUID.randomUUID();
        Instant createdAtValue = Instant.parse("2021-02-09T11:19:42.120Z");
        String emailValue = "test@email.com";
        String passwordHashValue = null;
        Role roleValue = Role.ADMIN;

        var sourceEntity = new UserAccountJpaEntity(
                idValue,
                emailValue,
                passwordHashValue,
                roleValue,
                true,
                createdAtValue,
                null);

        var expectedUserAccount = UserAccount.recreate(
                new UserAccountId(idValue),
                new Email(emailValue),
                null,
                roleValue,
                true,
                createdAtValue,


                null);

        assertThat(UserAccountMapper.toDomain(sourceEntity)).usingRecursiveComparison().isEqualTo(expectedUserAccount);
    }

    @Test
    void toEntityShouldCreateExpectedEntity() {

        UUID idValue = UUID.randomUUID();
        Instant createdAtValue = Instant.parse("2021-02-09T11:19:42.120Z");
        String emailValue = "test@email.com";
        String passwordHashValue = "passwordHashTest";
        Role roleValue = Role.ADMIN;

        var sourceUserAccount = UserAccount.recreate(
                new UserAccountId(idValue),
                new Email(emailValue),
                new PasswordHash(passwordHashValue),
                roleValue,
                true,
                createdAtValue,
                null);

        var expectedEntity = new UserAccountJpaEntity(
                idValue,
                emailValue,
                passwordHashValue,
                roleValue,
                true,
                createdAtValue,
                null);

        assertThat(UserAccountMapper.toEntity(sourceUserAccount)).usingRecursiveComparison().isEqualTo(expectedEntity);
    }
}