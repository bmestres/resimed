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
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccount;

import java.util.Optional;

public class LoginService implements LoginUseCase {

    private final UserAccountRepository userAccountRepository;
    private final PasswordHasherPort passwordHasher;
    private final AccessTokenIssuerPort accessTokenIssuer;

    public LoginService(UserAccountRepository userAccount, PasswordHasherPort passwordHasher, AccessTokenIssuerPort accessTokenIssuer) {

        checkInputData(userAccount, passwordHasher, accessTokenIssuer);

        this.userAccountRepository = userAccount;
        this.passwordHasher = passwordHasher;
        this.accessTokenIssuer = accessTokenIssuer;
    }

    @Override
    public LoginResult login(LoginCommand loginCommand) {

        Optional<UserAccount> allegedUserAccount = this.userAccountRepository.findByEmail(loginCommand.email());

        if(allegedUserAccount.isEmpty()) {
            throw new InvalidCredentialsException();
        }

        UserAccount userAccount = allegedUserAccount.get();

        if(!allegedUserAccount.get().canLogIn()) {
            throw new InvalidCredentialsException();
        }
        Optional <PasswordHash> allegedPasswordHash = userAccount.getPasswordHash();
        if(allegedPasswordHash.isEmpty()) {
            throw new InvalidCredentialsException();
        }
        PasswordHash passwordHash = allegedPasswordHash.get();

        if(!passwordHasher.matches(loginCommand.rawPassword(), passwordHash)) {
            throw new InvalidCredentialsException();
        }
        IssuedAccessToken issuedAccessToken = accessTokenIssuer.issue(userAccount.getId(), userAccount.getRole());

        return new LoginResult(issuedAccessToken.value(), issuedAccessToken.expiresAt());
    }

    private static void checkInputData(UserAccountRepository userAccount, PasswordHasherPort passwordHasher, AccessTokenIssuerPort accessTokenIssuer) {
        if(userAccount == null) {
            throw new IllegalArgumentException("User Account must not be NULL");
        }
        if(passwordHasher == null) {
            throw new IllegalArgumentException("Password Hasher must not be NULL");
        }
        if(accessTokenIssuer == null) {
            throw new IllegalArgumentException("Access Token Issuer must not be NULL");
        }
    }
}
