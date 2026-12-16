package cat.itacademy.s05.appointmentsapp.identity.application.service;

import cat.itacademy.s05.appointmentsapp.identity.application.InvalidCredentialsException;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginCommand;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginResult;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginUseCase;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.AccessTokenIssuerPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IssuedAccessToken;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.PasswordHasherPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.PasswordHash;

public class LoginService implements LoginUseCase {

    private final UserAccountRepository userAccountRepository;
    private final PasswordHasherPort passwordHasher;
    private final AccessTokenIssuerPort accessTokenIssuer;
    private final PasswordHash dummyPasswordHash;

    public LoginService(UserAccountRepository userAccount,
                        PasswordHasherPort passwordHasher,
                        AccessTokenIssuerPort accessTokenIssuer,
                        PasswordHash dummyPasswordHash) {

        checkInputData(userAccount, passwordHasher, accessTokenIssuer, dummyPasswordHash);

        this.userAccountRepository = userAccount;
        this.passwordHasher = passwordHasher;
        this.accessTokenIssuer = accessTokenIssuer;
        this.dummyPasswordHash = dummyPasswordHash;
    }

    @Override
    public LoginResult login(LoginCommand loginCommand) {

        var allegedUserAccount = this.userAccountRepository.findByEmail(loginCommand.email());

        var loginCandidate = allegedUserAccount
                .filter(userAccount->userAccount.canLogIn())
                .filter(userAccount -> userAccount.getPasswordHash().isPresent());

        var hashToCheck = loginCandidate.flatMap(userAccount-> userAccount.getPasswordHash()).orElse(dummyPasswordHash);

        var passwordHashMatches = passwordHasher.matches(loginCommand.rawPassword(), hashToCheck);

        if(loginCandidate.isEmpty() || !passwordHashMatches) {
            throw new InvalidCredentialsException();
        }

        var userAccount = loginCandidate.get();

        IssuedAccessToken issuedAccessToken = accessTokenIssuer.issue(userAccount.getId(), userAccount.getRole());

        return new LoginResult(issuedAccessToken.value(), issuedAccessToken.expiresAt());
    }

    private static void checkInputData(UserAccountRepository userAccount,
                                       PasswordHasherPort passwordHasher,
                                       AccessTokenIssuerPort accessTokenIssuer,
                                       PasswordHash dummyPasswordHash) {
        if(userAccount == null) {
            throw new IllegalArgumentException("User Account must not be NULL");
        }
        if(passwordHasher == null) {
            throw new IllegalArgumentException("Password Hasher must not be NULL");
        }
        if(accessTokenIssuer == null) {
            throw new IllegalArgumentException("Access Token Issuer must not be NULL");
        }
        if(dummyPasswordHash == null) {
            throw new IllegalArgumentException("Password Hash must not be NULL");
        }
    }
}
