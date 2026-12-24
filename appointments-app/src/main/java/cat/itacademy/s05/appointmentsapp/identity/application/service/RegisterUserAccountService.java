package cat.itacademy.s05.appointmentsapp.identity.application.service;

import cat.itacademy.s05.appointmentsapp.identity.application.EmailAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.RegisterUserAccountUseCase;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IdentityProviderPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
public class RegisterUserAccountService implements RegisterUserAccountUseCase {

    private final UserAccountRepository userAccountRepository;
    private final IdentityProviderPort identityProvider;
    private final IdGeneratorPort idGenerator;
    private final Clock clock;

    public RegisterUserAccountService(UserAccountRepository userAccountRepository,
                                      IdentityProviderPort identityProviderPort,
                                      IdGeneratorPort idGenerator,
                                      Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.identityProvider = identityProviderPort;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Override
    public UserAccountId register(Email email, Role role) {

        if (userAccountRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException();
        }

        var keycloakUserId = identityProvider.createAccount(email);

        var id = new UserAccountId(idGenerator.generate());

        try {
            userAccountRepository.save(
                    UserAccount.create(id, keycloakUserId, email, role, Instant.now(clock))
            );
        } catch (RuntimeException e) {

            identityProvider.deleteUserAccount(keycloakUserId);

            throw e;
        }

        identityProvider.sendAccountSetupEmail(keycloakUserId);

        return id;
    }
}
