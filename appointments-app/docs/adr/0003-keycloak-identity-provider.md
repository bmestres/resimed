# ADR 0003: Keycloak as identity provider

- **Status:** Accepted
- **Date:** 2026-12-17
- **Supersedes:** ADR 0002 as a whole, and ADR 0001 point 4 (password hashing) and point 5 as it applies to staff activation, password recovery and email verification.
- **Keeps:** ADR 0001 point 3 (per-request user check), the single-use links of point 5 that are not about accounts (Referent invitation, if it stays outside Keycloak), and the API keys for origins.

## Context

ADR 0002 moved login to Spring Authorization Server running inside this application. It works end to end: authorization code + PKCE, RS256 tokens from a persistent key, `sub` = user UUID.

Robust security is the main goal of this project. Measured against that, the in-app authorization server leaves a lot to build and maintain by hand:

- Brute-force protection and lockout on the login page.
- Multi-factor authentication.
- Password policies, password reset and account activation emails.
- Keeping a browser user logged in. Spring Authorization Server never issues refresh tokens to public clients, so the SPA would rely on silent re-authentication or on custom, security-critical token code.
- Logout, session management and signing-key rotation.

Keycloak is an open-source identity provider (OpenID Connect and OAuth 2.0) that provides all of these as configuration. It is widely deployed and works with Spring Security's resource server through standard OIDC discovery.

## Decision

1. **Keycloak is the identity provider.**
   - One realm, `resimed`. Keycloak owns the login page, credentials, MFA, sessions, tokens and signing keys.
   - Locally, Keycloak runs in `docker-compose.yaml` and imports a realm file committed to the repository, so every environment starts from the same configuration.
   - The in-app authorization server, the old `POST /auth/login` and the HS256 code are removed.
2. **The SPA logs in with the authorization code flow and PKCE**, as a public client (`resimed-spa`).
   - PKCE with `S256` required; exact redirect URIs per environment; no implicit flow, no direct access grants (password grant).
   - Access tokens live 20 minutes.
   - Refresh tokens are issued and **rotated**: each one can be used once ("Revoke Refresh Token" on, maximum reuse 0).
   - Session limits: 30 minutes idle, 10 hours maximum (one shift). After that the user logs in again.
   - The SPA keeps tokens in memory only.
3. **The API is an OAuth 2.0 resource server that trusts Keycloak.**
   - The decoder is configured with Keycloak's `issuer-uri`: keys come from Keycloak's JWKS endpoint (key rotation needs no deploy), and `iss` is validated.
   - `aud` is validated too: an audience mapper on `resimed-spa` adds `resimed-api` to access tokens, and the API rejects tokens without it.
   - Signature, `exp` and `nbf` are validated as before.
4. **Roles and account state stay in the application.**
   - Keycloak answers "who is this person"; the application decides what they may do. No roles are defined in Keycloak, and the API ignores any role in the token.
   - `UserAccount` stores the Keycloak user ID (the token's `sub`).
   - The per-request user check (ADR 0001 point 3) is unchanged in spirit: `ActiveUserJwtConverter` loads the user by `sub`, checks that they are active, and builds the authorities from the stored role. Any failure is a `401`.
5. **The application manages Keycloak accounts through the Admin API**, behind an outbound port in the identity feature.
   - A confidential client (`resimed-backend`) with the client-credentials grant and only the `manage-users` role (least privilege).
   - Registering a user creates the Keycloak account and sends Keycloak's own action email (set password, verify email). This replaces the hand-built activation and recovery links.
   - Deactivating a user disables the Keycloak account and ends their sessions, in addition to the per-request check, which already blocks them on the next request.
6. **Login protections are switched on in the realm:**
   - Brute-force detection with temporary lockout.
   - Password policy: minimum length 12, not equal to the username or email. Hashing is Keycloak's.
   - MFA (TOTP or WebAuthn) is available; making it mandatory for administrators is an open point below.

## Alternatives considered

- **Keep Spring Authorization Server (ADR 0002).** Works and keeps one deployable, but every protection listed in the context would be written and maintained here. Rejected given the project's focus on security.
- **Amazon Cognito.** Managed, so nothing to run or patch. Ties the project to AWS, is harder to reproduce locally and in tests, and is less configurable. Worth reconsidering if running Keycloak in production becomes the main cost.
- **Other open-source providers** (Authentik, Zitadel, Ory). Viable, but Keycloak is the most widely used with Spring and the best documented.
- **Roles in Keycloak.** Would put permissions in two places that must agree. Rejected: Keycloak handles identity only.
- **Backend-for-frontend (BFF) now.** Keeps tokens out of the browser entirely and is the most recommended pattern for browser apps. Deferred, not rejected: decided when the SPA is built, before production with real resident data.

## Consequences

- One more system to run: locally a container; in production a Keycloak service with its own database, upgrades and backups.
- Users exist in two places. The Keycloak ID links them. Registration creates the Keycloak account first and the `UserAccount` second; if saving the `UserAccount` fails, the Keycloak account is deleted.
- New column on `user_account` for the Keycloak ID; `password_hash` is dropped in a later migration once nothing reads it.
- Removed: `AuthorizationServerConfig`, the RSA key properties, `UserAccountDetailsService`, `RoleClaimTokenCustomizer`, `AuthController`, `LoginService`, `JwtAccessTokenIssuer`, `AccessTokenIssuerPort`, `JWT_SECRET` and their tests. The "changed role" check disappears, because the token no longer carries a role.
- New dependency for tests: a Keycloak Testcontainer. End-to-end security tests use real tokens issued by it (a test-only realm may enable a test client for this).
- CORS must allow the SPA origin on the API. Keycloak's own CORS for the token endpoint is set on the `resimed-spa` client (web origins).
- CSRF protection is disabled on the API chain: it keeps no session and sets no cookies, so there is no automatic       
  credential for a CSRF attack to use (amended 2026-12-20). 

## Open points

- **MFA:** mandatory for administrators from the start, or later?
- **BFF:** decide when the SPA is built.
- **Production hosting** of Keycloak and its database.
- **Referent invitation:** a Keycloak action email, like staff, or a separate single-use link (ADR 0001 point 5).
- **Care Home deactivation** (ADR 0001 point 3) is still to be added to the per-request check.
