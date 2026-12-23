# ADR 0001: Authentication and session mechanism for people

- **Status:** Accepted. Points 1–2 superseded by [ADR 0002](0002-authorization-server.md), itself superseded by [ADR 0003](0003-keycloak-identity-provider.md); point 4 and the account links of point 5 superseded by ADR 0003.
- **Date:** 2026-11-18 (accepted 2026-12-03, point 3 amended 2026-12-10)
- **Scope:** Staff, Referents and administrators. Origins (client systems) are out of scope: they use opaque API keys, see "Origins" below.

## Context

The backend is a stateless Spring Boot service (containers on ECS Fargate). The frontend is a separate React SPA served from S3/CloudFront. Permissions are computed on the server on every request, and deactivating a Care Home, a staff member or a connection must take effect immediately. The stack table already fixes "Spring Security + JWT for people". This ADR fixes the details.

## Decision

1. **Access token: JWT, lifetime 1 hour.**
   - Signed with HS256 (single service, one secret held in the environment secrets store). Revisit if a second service ever validates tokens.
   - Claims: `sub` (user UUID), `role`, `iat`, `exp`, `jti`. No names, emails, patient data or Care Home data.
   - The token is sent as `Authorization: Bearer ...` and kept **in memory only** in the SPA (never `localStorage`).
   - The `role` claim is informational (useful to the SPA and in logs). Authorization never relies on it: the authorities used for access decisions come from the user loaded in the per-request check (point 3).
2. **Refresh token: opaque, random, rotated on every use.**
   - 256-bit random value. Only its SHA-256 hash is stored (table `refresh_token`: user, hash, family id, issued at, expires at, used at, revoked at).
   - Lifetime: 14 days, absolute per family.
   - **Rotation with reuse detection:** using a refresh token returns a new one and marks the old one as used. If an already-used token is presented again, the whole family is revoked.
   - Sent as an `HttpOnly`, `Secure` cookie, `Path=/auth/refresh`, `SameSite=Strict` (or `Lax`). This requires the SPA and the API to share the same registrable domain (for example `app.example.com` and `api.example.com`). The refresh endpoint also requires a custom header, as a second CSRF defence.
3. **Revocation: the database is checked on every request.**
   - A JWT cannot be revoked before it expires, so the 1-hour lifetime is **not** the revocation window. A custom JWT authentication converter loads the user through a port and checks: user active, Care Home active (staff), role unchanged. It runs after the token's signature and expiry are validated, so no separate filter is needed.
   - Connection state (for Care Home access to appointments) is checked in the use case, because it depends on the resident being requested and the converter only sees the token.
   - Deactivating a user, a Care Home, or ending a connection takes effect on the next request. It also revokes the user's refresh token families.
   - Cost: one cheap indexed lookup per request. Acceptable at this scale; a cache with explicit invalidation can be added later if needed.
   - The converter builds the request's authorities from the loaded user, not from the token. If any of its checks fails, it throws an `AuthenticationException` and the request is rejected with `401`. When the stored role differs from the `role` claim, the client refreshes and gets a token that matches.
4. **Password hashing: bcrypt**, through Spring Security's `DelegatingPasswordEncoder`.
   - Strength (cost) 12. Passwords are limited to 72 bytes by bcrypt: validate the maximum length and reject longer ones instead of silently truncating.
   - Stored with the `{bcrypt}` prefix, so migrating to Argon2id later is possible without breaking existing passwords (re-hash on next successful login).
5. **Single-use links** (staff activation, Referent invitation, password recovery, email verification): random 256-bit token, only the hash stored, short expiry, single use, generic responses that do not reveal whether an account exists.

## Origins (not people)

Origins authenticate with an opaque API key (`Authorization: Bearer ...`). The origin is deduced from the key. Only a **SHA-256 hash** is stored (the keys are long random values, so a slow hash is unnecessary). Keys can be rotated and revoked by an administrator. The event endpoint answers `401` for an invalid or revoked key, `400` for an invalid body and `202` otherwise, whether the event is accepted or discarded (amended 2026-12-23). Who can authorize a connection is decided in [ADR 0004](0004-connection-and-data-rights.md).

## Alternatives considered

- **Server-side sessions:** simple revocation, but needs shared session storage across containers and sticky behaviour with a separate SPA origin. Rejected.
- **Access token of 15 minutes:** smaller exposure if a token leaks, but since every request already checks the database, the extra security gain is small and the user would refresh more often. We chose 1 hour; reduce it if the threat model changes.
- **Refresh token in `localStorage`:** readable by any injected script. Rejected.
- **Argon2id:** stronger against GPU attacks; needs Bouncy Castle. Deferred, not rejected: the delegating encoder keeps the door open.
- **Separate Authorization Server** (Spring Authorization Server, Keycloak): the standard choice when several services or third-party clients consume tokens. With one backend and one first-party SPA it adds a service to run and secure for no gain. Revisit together with HS256 if a second service ever validates tokens.
- **OAuth 2 `password` grant:** deprecated, and removed in OAuth 2.1. A dedicated `POST /auth/login` endpoint does the same job without implementing OAuth 2 flows we do not need. (`authorization_code` would require the separate Authorization Server above.)
- **`UserDetailsService` / `AuthenticationManager` for login:** the usual Spring Security approach, but it would put framework types at the centre of the login flow and bypass the application layer. Login is a use case behind ports instead (`UserAccountRepository`, `PasswordHasherPort`, `AccessTokenIssuerPort`); the adapters wrap Spring's `PasswordEncoder` and `JwtEncoder`. Spring Security is used for what it does best here: validating the Bearer token on each request.
- **Legacy `spring-security-oauth2` project** (`JwtTokenStore`, `JwtAccessTokenConverter`, `TokenEnhancer`): end of life since 2022 and absent from Spring Security 6+. Its modern equivalents are `NimbusJwtDecoder`, `JwtAuthenticationConverter` and `JwtEncoder`.

## Consequences

- One extra table (`refresh_token`) and a user lookup in the database on every authenticated request.
- The SPA must call `/auth/refresh` when the access token expires and handle a failed refresh by sending the user to login.
- Frontend and API must share a registrable domain in every environment (local development included, using a proxy or a shared host name).
- Rotation with reuse detection means two tabs refreshing at the same time must be handled carefully (short grace window or a single refresh coordinator in the SPA).

## Open points

- Account lockout / rate limiting on login and refresh endpoints: define in the authentication issue.
- Multi-factor authentication: out of scope for the MVP.
