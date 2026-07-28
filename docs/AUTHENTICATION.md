# Authentication & Identity

## Why this exists

`/api/auth/login` was returning `ERR_CONNECTION_REFUSED` because no route,
`User` entity, or Spring Security configuration existed anywhere in the
project — `spring-boot-starter-security` had been deliberately left out of
`pom.xml` (see the old comment there) until this was built.

## What was added

- `com.smart.tutor.identity.model.User` — a new, separate authentication
  root. **Not** merged into the existing `Student` entity, because `Student`
  (no password/auth fields, `Long id`, referenced by id across the existing
  39 controllers) is a domain/profile record, not a security principal.
  `User` optionally links to a `Student` row via `student_id`.
- `V3__identity_domain.sql` — Flyway migration for the new `users` table.
  This project's schema is Flyway-owned (`ddl-auto: validate`), so the
  entity alone would not have created its table.
- `SecurityConfig` — explicitly `permitAll()`s every route except
  `/api/auth/me`, so none of the pre-existing 39 controllers get locked
  behind a login form. Widen this deliberately, route by route, as each
  frontend area is ready to require a token.
- CORS is now configured (there was none before) via
  `app.cors.allowed-origins`, defaulting to `http://localhost:5173`
  (the Vite dev server). Override with the `FRONTEND_ORIGINS` env var
  (comma-separated) for other environments.
- JWT issuing/validation (`jjwt`) via `JwtService` /
  `JwtAuthenticationFilter`. Token secret comes from `app.jwt.secret`
  (`JWT_SECRET` env var) — **the default in `application.yml` is for local
  dev only; override it for any real deployment.**

## Endpoints

| Method | Path                | Auth required | Notes |
|--------|---------------------|----------------|-------|
| POST   | `/api/auth/register`| No             | Creates a `User`, returns `{ token, user }` |
| POST   | `/api/auth/login`   | No             | Returns `{ token, user }` |
| GET    | `/api/auth/me`      | Yes (Bearer)   | Returns the current user |

`AuthResponse`'s `token`/`user` field names are a reasonable default, not
something read from the frontend's actual request/response contract — check
your frontend's API client and rename if it expects different field names.

## Getting your first account

No seed user is provided (a hand-written password hash can't be verified
without running it), so create your first account by calling
`POST /api/auth/register` once the backend is running, e.g.:

```
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"changeme123","firstName":"Test","lastName":"User","role":"STUDENT"}'
```

## What this does not cover (see conversation notes)

- The `/teacher/ai-assistant` 404 seen in the frontend is a separate,
  frontend-only routing issue — this backend change has no effect on it.
- Refresh tokens, email verification, password reset, and OAuth were
  intentionally left out of this pass to keep the change reviewable and
  correct rather than large and unverified.
