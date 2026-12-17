# ADR 0002: Spring Authorization Server with authorization code + PKCE

- **Status:** Superseded by [ADR 0003](0003-keycloak-identity-provider.md) (2026-12-17). Never fully implemented: steps up to the token customizer were built and then replaced.
- **Date:** 2026-12-15
- **Supersedes:** ADR 0001, points 1 (access token) and 2 (refresh token), and the rejected alternatives "Separate Authorization Server" and "OAuth 2 `password` grant" as they relate to login.
- **Keeps:** ADR 0001, points 3 (per-request user check), 4 (password hashing) and 5 (single-use links), and the API keys for origins.

## Context

ADR 0001 chose a custom `POST /auth/login` endpoint that checks the password and returns an HS256 JWT, plus hand-written refresh tokens with rotation and reuse detection. The login endpoint and the per-request user check are built; refresh tokens, logout and the rest are not.

Two things changed:

- In Spring Security 7, Spring Authorization Server is part of Spring Security itself (`http.oauth2AuthorizationServer(...)`, Boot starter `spring-boot-starter-security-oauth2-authorization-server`). It can run inside this application as its own filter chain. ADR 0001 rejected it because it "adds a service to run", which no longer holds.
- A direct "send the password, get a token" endpoint is effectively the OAuth `password` grant, which current guidance drops (OAuth 2.1, RFC 9700). The standard for a browser SPA is the authorization code flow with PKCE.

The work still pending from ADR 0001 (refresh-token rotation, reuse detection, revocation, logout) is what an authorization server already provides. Writing it by hand adds security-critical code that the framework already ships.

## Decision

1. **Spring Authorization Server runs inside this application**, as its own `SecurityFilterChain`, ordered before the others.
   - Three chains, in order: authorization-server endpoints; the login page (`formLogin`); the API (resource server), restricted with a `securityMatcher`.
   - Moving it to a separate service is revisited if a second service ever needs tokens.
2. **Login uses the authorization code flow with PKCE.**
   - The SPA is registered as a public client: client authentication `none`, grant type `authorization_code`, PKCE required, fixed redirect URIs per environment.
   - The password is entered only on the authorization server's login page, never sent to the API.
3. **Tokens are signed with RS256.**
   - The RSA private key is loaded from the environment secrets store, never generated at startup (a generated key would invalidate all tokens on every deploy and differ between containers).
   - The resource server verifies tokens with the public key only. While the authorization server runs in this application, the decoder is built from the same key source (`OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource)`). If it moves out, the decoder switches to `issuer-uri`, which also validates `iss`.
   - The decoder validates `iss` (this authorization server) and `aud` (the SPA's client ID) in addition to the signature and `exp`/`nbf`.
   - This replaces HS256 and `JWT_SECRET`.
4. **Users are loaded through the existing port.**
   - A `UserDetailsService` adapter reads users through `UserAccountRepository`; passwords are checked with the existing `PasswordEncoder` (BCrypt 12, `{bcrypt}` prefix, ADR 0001 point 4).
   - The domain `UserAccount` stays the source of truth.
5. **Access-token claims stay as today**, set by an `OAuth2TokenCustomizer<JwtEncodingContext>`:
   - `sub` = user UUID (not the email, which would be the default), `role`.
   - No names, emails, patient data or Care Home data.
   - Access-token lifetime: 1 hour, as in ADR 0001. It is one setting and can be shortened later.
6. **The per-request user check (ADR 0001 point 3) is unchanged.** `ActiveUserJwtConverter` still loads the user by `sub`, checks that they can authenticate with the claimed role, and builds the authorities from the loaded user.
7. **Authorizations are stored in the database** (JDBC authorization service and consent service), with their tables created by Flyway, because several containers run behind the load balancer. Registered clients may stay in configuration.

## Alternatives considered

- **Keep the custom login endpoint and write refresh tokens by hand (ADR 0001).** Works, but keeps a non-standard password flow and adds security-critical code that the framework already provides. Rejected.
- **External identity provider (Keycloak, Amazon Cognito).** Removes the login code from the application entirely and adds MFA and federation out of the box. Not chosen now: one more system to run or integrate, and its user store would have to be kept in sync with `UserAccount`. Spring Authorization Server can be replaced by one later without changing the resource server, apart from the `issuer-uri`.
- **Backend-for-frontend (BFF).** Tokens never reach the browser; the SPA holds only an `HttpOnly` session cookie. Ranked highest by the current IETF guidance for browser apps, but adds another component. Deferred as the next step up.
- **Keep HS256.** Whoever can check a token can also create one, and keys cannot be published or rotated cleanly. Rejected.

## Consequences

- `POST /auth/login`, `AuthController`, `LoginService`, `JwtAccessTokenIssuer`, `AccessTokenIssuerPort` and their tests are removed once the new flow works.
- The planned `refresh_token` table from ADR 0001 is not built.
- The SPA uses an OAuth/OIDC client library for the authorization code + PKCE flow, keeps the access token in memory, and calls the API with `Authorization: Bearer ...`.
- CORS must allow the SPA origin on the token endpoint and the API.
- CSRF stays enabled on the API chain once the custom login endpoint is gone: the resource server already exempts requests that carry a Bearer token.
- End-to-end security tests sign tokens with the RSA key instead of the shared secret.
- New dependency: `spring-boot-starter-security-oauth2-authorization-server`.
- New secret: the RSA private key, per environment.

## Open points

- **Keeping the user logged in after the access token expires.** The 7.0 reference does not state whether refresh tokens are issued to public clients. Settle in the first implementation step: either refresh tokens with rotation, or silent re-authentication against the authorization server's login session.
- **Logout:** end the authorization server session and revoke the authorization (OIDC logout or token revocation endpoint).
- **Rate limiting / lockout on the login page:** carried over from ADR 0001.
- **Multi-factor authentication:** still out of scope for the MVP; easier to add on the authorization server's login page than on a custom endpoint.
