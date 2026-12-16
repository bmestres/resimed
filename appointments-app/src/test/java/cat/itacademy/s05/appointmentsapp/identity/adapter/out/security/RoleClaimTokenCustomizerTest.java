package cat.itacademy.s05.appointmentsapp.identity.adapter.out.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoleClaimTokenCustomizerTest {

    @Test
    void accessTokenShouldGetRoleClaimWithoutPrefix() {

        var principal = UsernamePasswordAuthenticationToken.authenticated(
                UUID.randomUUID(),
                null,
                List.of(new SimpleGrantedAuthority("FACTOR_PASSWORD"),
                        new SimpleGrantedAuthority("ROLE_ADMIN")));

        var context = JwtEncodingContext.with(
                        JwsHeader.with(SignatureAlgorithm.RS256),
                        JwtClaimsSet.builder())
                .principal(principal)
                .tokenType(OAuth2TokenType.ACCESS_TOKEN)
                .build();

        new RoleClaimTokenCustomizer().customize(context);

        assertEquals("ADMIN", context.getClaims().build().getClaim("role"));
    }
}