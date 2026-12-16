package cat.itacademy.s05.appointmentsapp.identity.adapter.out.security;

import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

public class RoleClaimTokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

    @Override
    public void customize(JwtEncodingContext context) {
        if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
            return;
        }
        var allegedGrantedAuthority = context.getPrincipal().getAuthorities()
                .stream()
                .filter(authority -> authority.getAuthority().startsWith("ROLE_"))
                .findFirst();

        if (allegedGrantedAuthority.isEmpty()) {
            throw new IllegalStateException("Principal has no ROLE_");
        }

        var strippedAuthority = allegedGrantedAuthority.get().getAuthority().replaceFirst("ROLE_", "");

        context.getClaims().claim("role", strippedAuthority);
    }
}
