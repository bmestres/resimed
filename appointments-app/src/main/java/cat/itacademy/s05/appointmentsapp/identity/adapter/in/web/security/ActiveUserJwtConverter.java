package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.KeycloakUserId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

public class ActiveUserJwtConverter implements Converter <Jwt, AbstractAuthenticationToken> {

    private final UserAccountRepository userAccountRepository;
    private static final String INVALID_TOKEN_MESSAGE = "Invalid token";

    public ActiveUserJwtConverter(UserAccountRepository userAccountPort) {
        this.userAccountRepository = userAccountPort;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt token) {

        KeycloakUserId keycloakUserId;

        try {
            keycloakUserId = new KeycloakUserId(token.getSubject());
        } catch(IllegalArgumentException e) {
            throw new InvalidBearerTokenException(INVALID_TOKEN_MESSAGE);
        }

        var allegedAccount = userAccountRepository
                .findByKeycloakUserId(keycloakUserId)
                .filter(userAccount -> userAccount.isActive());

        if(allegedAccount.isEmpty()) {
            throw new InvalidBearerTokenException(INVALID_TOKEN_MESSAGE);
        }

        var userAccount = allegedAccount.get();

        var authoritiesList = List.of(
                new SimpleGrantedAuthority(String.format("ROLE_%s", userAccount.getRole().name()))
        );

        return new JwtAuthenticationToken(
                token,
                authoritiesList,
                userAccount.getId().value().toString()
        );
    }
}
