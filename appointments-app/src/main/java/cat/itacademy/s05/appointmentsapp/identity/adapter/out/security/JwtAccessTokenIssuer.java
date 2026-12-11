package cat.itacademy.s05.appointmentsapp.identity.adapter.out.security;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.AccessTokenIssuerPort;
import cat.itacademy.s05.appointmentsapp.identity.application.port.out.IssuedAccessToken;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

public class JwtAccessTokenIssuer implements AccessTokenIssuerPort {

    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final IdGeneratorPort idGeneratorPort;
    private static final Duration LIFETIME = Duration.ofHours(1);

    public JwtAccessTokenIssuer(JwtEncoder jwtEncoder, Clock clock, IdGeneratorPort idGeneratorPort) {
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.idGeneratorPort = idGeneratorPort;
    }

    @Override
    public IssuedAccessToken issue(UserAccountId userAccountId, Role role) {

        var issuedAt = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        var expiresAt = issuedAt.plus(LIFETIME);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.format("%s", userAccountId.value()))
                .claim("role", role.name())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .id(String.format("%s",idGeneratorPort.generate()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        var token = this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new IssuedAccessToken(token, expiresAt);
    }
}
