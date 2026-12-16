# ENSA Labs — Backend

Spring Boot 4 (Java 21) REST API for the research labs platform of ENSA Béni Mellal:
labs, teams, members, publications, theses, collaborations, equipment and competences.
The Angular frontend lives in the `frontend` repository.

## Deployment

Step-by-step guide for the school server (Apache, systemd, PostgreSQL, resources needed):
[`docs/ENSA-Labs-Guide-deploiement.pdf`](docs/ENSA-Labs-Guide-deploiement.pdf) (in French).

## Requirements

- Java 21
- PostgreSQL (a database named `ensa_labs` by default)

## Run

Configure the required settings below before the first run or integration test.

```bash
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080`, Swagger UI on `http://localhost:8080/swagger-ui.html`.

On an **empty** database the seeders create the roles, the admin account and the LaRESI / LRSTA
data (members, teams, resources, collaborations, productions). On an existing database only the
roles and the admin account are checked: lab content is then managed from the dashboard and is
never overwritten on restart.

## Configuration

Run from the backend directory. Spring reads `secrets/.env` (KEY=VALUE lines) as UTF-8 Java properties.
The file is ignored by Git. Environment variables override file values. Use one assignment per
line, with no shell quotes or `export` prefix. Do not copy secrets into Angular or a tracked file.

### Server setup for astra

1. Back up the database. Use the existing backend service account and working directory.
   For systemd, check the unit's `WorkingDirectory` or use an absolute `EnvironmentFile`
   readable only by the service owner. Do not copy the local key to the server.
2. For a **new** server file, run the following from the backend working directory as the
   service owner. These commands refuse to overwrite an existing file. Keep any existing
   export salt if exported identifiers need to remain stable.

   ```sh
   (
     set -euC
     umask 077
     mkdir -p secrets
     jwt=$(openssl rand -hex 64)
     salt=$(openssl rand -hex 64)
     printf 'JWT_SECRET=%s\nEXPORT_SALT=%s\n' "$jwt" "$salt" > secrets/.env
   )
   ```

3. Use a private editor to add `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and
   `ENSA_DEFAULT_PASSWORD` (keep the existing shared value). Set `MAIL_USERNAME`
   and `MAIL_PASSWORD` there if SMTP is configured.
   Verify restrictive file permissions and remove any obsolete JWT override in the service.
   Keep the key stable across restarts. All replicas of one service must use the same key.
4. Deploy the matching frontend and backend together. The default Hibernate update adds
   nullable `failed_logins` (integer), `login_window_start` and `login_blocked_until`
   (timestamp with time zone) to `users`. Provision them before startup if DDL is disabled.
   Restart only ENSA Labs. A new signing key invalidates outstanding access and refresh tokens.
5. Verify public pages, sign-in and role-specific access. Use a disposable account for lockout
   tests. Database corrections made locally are not applied by deploying the code.

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | Required | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | Required | Database credentials |
| `SERVER_PORT` | `8080` | HTTP port |
| `JWT_SECRET` | Required | Random HMAC signing key, at least 32 characters |
| `EXPORT_SALT` | External | Private salt for export anonymization |
| `ENSA_DEFAULT_PASSWORD` | Required | Shared initial password for accounts without a CIN or explicit password |
| `JWT_ACCESS_EXPIRATION_MS` | `1800000` (30 min) | Access token lifetime |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` (7 days) | Refresh token lifetime |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Comma-separated frontend origins |
| `UPLOAD_DIR` | `uploads` | Folder for uploaded images (git-ignored) |

## Security model

Five failed passwords within a 15-minute window block new sign-ins for that account for 15 minutes. Email and username share the database counter. A successful login or password recovery clears the counter. A temporary block does not change a manual suspension.

Authentication is stateless JWT:

- `POST /api/auth/login` returns `{ accessToken, refreshToken, expiresIn }`.
- `POST /api/auth/refresh` exchanges a refresh token for a new pair.
- `GET /api/account/me` returns the account, its roles and its lab / team scope.

Four authorization roles (`User.roles`). The business role inside a lab stays on `Member.roleInLab`.
A user's lab / team scope comes from the member linked to the account.

| Role | Can do |
|---|---|
| `ROLE_SUPER_ADMIN` | Everything: labs, users, roles, research themes, all lab data |
| `ROLE_LAB_DIRECTOR` | In **his lab**: update the lab, manage teams, members, collaborations, resources, axes, publications, theses |
| `ROLE_TEAM_LEADER` | In **his lab**: create / update theses and productions; create / update publications of **his teams** |
| `ROLE_RESEARCHER` | Create publications in **his lab**, update **his own** publications |

All `GET` endpoints of the public website are anonymous. Role checks use `@PreAuthorize`
(`recherche/ws/Authorities.java`); lab / team ownership is enforced in the services by
`AccessControlService`. Errors come back as `{ message, details, errors? }` with 400 / 401 / 403 / 404 / 409.

### Publication review

Publications and communications go through a review before reaching the public website:

- A record created or edited by someone who cannot review it (a researcher) is `PENDING`.
- The lab director, the leader of the record's team and the super admin are reviewers: what they
  create is `VALIDATED` directly, and they approve (`POST /api/publications/{id}/validate`, optional
  comment) or reject (`POST /api/publications/{id}/reject`, comment required) pending records.
  The reviewer and the date are stored (`validatedBy`, `validatedAt`).
- When the author edits a validated or rejected record, it goes back to `PENDING`.
- Public endpoints (`/api/publications`, `/api/productions/...`, lab pages) only return validated records;
  the dashboard uses `GET /api/publications/manage` (authenticated, with the review state).
- A journal article needs a DOI or a `link`. `GET /api/publications/duplicates?doi=&title=&year=`
  lists records with the same DOI (any form) or the same title and year.

Publications that existed before the workflow are marked validated on the first start.

### Seeded accounts (empty database)

Lab members are the only source of professor and doctoral accounts. Existing non-member accounts are retained. The four configured super administrators are provisioned separately. Initial passwords come from the private staff file or the configured shared default.

Directors, deputies and team leads must be permanent teaching members of their own lab. Manual grants require the corresponding appointment.

Databases created before this version are migrated on start: the old `ADMIN` / `RESEARCHER`
roles are renamed to `ROLE_SUPER_ADMIN` / `ROLE_RESEARCHER`, and lab directors and team
responsables receive their new role once.

## Main endpoints

| Resource | Path | Notes |
|---|---|---|
| Labs | `/api/labs` | `acronym/{acronym}`; `thematiquesRecherche` replaces `domainesRecherche`; `shortTitle` = menu name |
| Teams | `/api/equipes` | `lab/{acronym}` |
| Members | `/api/members` | `image` = uploaded picture path |
| Publications | `/api/publications` | attached automatically to the lab production (communications by type); `manage`, `duplicates`, `{id}/validate`, `{id}/reject` |
| Theses | `/api/theses` | attached automatically to the lab production |
| Productions | `/api/productions` | `lab/{acronym}` returns an empty production when none exists |
| Collaborations | `/api/collaborations` | `academic`, `industrial`, `lab/{acronym}`; optional `logo` |
| Competences / Equipment | `/api/competences`, `/api/equipments` | `lab/{acronym}` |
| Research axes | `/api/axes-recherche` | linked to a lab or to a team |
| Research themes | `/api/thematiques-recherche` | shared catalogue (super admin) |
| Users / roles | `/api/users`, `/api/roles` | super admin |
| Account | `/api/account/me`, `/api/account/password`, `/api/account/stats` | authenticated |
| Files | `GET /api/files/get-image?path=`, `POST /api/files/image` (multipart `file`, `folder`) | paths are relative to `UPLOAD_DIR` |

## Tests

```bash
./mvnw test -Dtest='JWTHelperTest,AccessControlServiceTest,PublicationMatchingTest'
```

These unit tests need no database. `LabsApplicationTests` starts the full context and needs PostgreSQL.
