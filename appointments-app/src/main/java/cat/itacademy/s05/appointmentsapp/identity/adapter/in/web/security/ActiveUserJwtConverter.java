package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;


import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.UUID;


public class ActiveUserJwtConverter implements Converter <Jwt, AbstractAuthenticationToken> {

    private final UserAccountRepository userAccountPort;

    public ActiveUserJwtConverter(UserAccountRepository userAccountPort) {
        this.userAccountPort = userAccountPort;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt token) {

        var userAccountId = new UserAccountId(UUID.fromString(token.getSubject()));

        var claimedRole = Role.valueOf(token.getClaimAsString("role"));

        var userAccount = userAccountPort.findById(userAccountId);

        if(userAccount.isEmpty()) {
            throw new InvalidBearerTokenException("Invalid token");
        }

        if(!userAccount.get().canAuthenticateAs(claimedRole)) {
            throw new InvalidBearerTokenException("Invalid token");
        }

        var authorities = List.of(
                new SimpleGrantedAuthority(String.format("ROLE_%s",userAccount.get().getRole().name()))
        );

        return new JwtAuthenticationToken(token, authorities, token.getSubject());
    }
}
