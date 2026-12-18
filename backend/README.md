# Portfolio API

Spring Boot 4.2.0 / Java 25 backend for the Jirachis Portfolio Platform.

## Local development

From the repository root, copy `.env.example` to `.env`, replace all example
secrets, and start PostgreSQL:

```powershell
docker compose up -d postgres
Set-Location .\backend
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

Set `JAVA_HOME` to JDK 25 if the active shell uses another Java version.
PostgreSQL configuration is read from `DB_URL`, `DB_USERNAME`, and
`DB_PASSWORD`. `JWT_SECRET` must be a high-entropy secret of at least 64 bytes.
Configure `ADMIN_BOOTSTRAP_EMAIL` and `ADMIN_BOOTSTRAP_PASSWORD` to create the
first administrator; the password must be between 12 and 72 characters and is
stored as a BCrypt hash.

The context/integration tests use a test-scoped H2 database. Production
configuration uses PostgreSQL, validates the schema, and runs Flyway migrations
from the central `../database/migrations/` directory, packaged as
`classpath:db/migration`.

## Implemented endpoints

| Method | Path | Access |
| --- | --- | --- |
| GET | `/api/v1/auth/csrf` | Public |
| POST | `/api/v1/auth/login` | Public, CSRF protected |
| POST | `/api/v1/auth/logout` | Public, CSRF protected |
| GET | `/api/v1/admin/me` | Administrator |
| GET/PUT | `/api/v1/public/profile`, `/api/v1/admin/profile` | Public / Administrator |
| GET | `/api/v1/public/projects` | Public, paginated/searchable |
| GET | `/api/v1/public/projects/{slug}` | Public, published projects only |
| GET | `/api/v1/public/categories` | Public |
| GET/POST/PUT/DELETE | `/api/v1/admin/projects` | Administrator |
| POST/PUT/DELETE | `/api/v1/admin/categories` | Administrator |
| GET/POST/PUT/DELETE | `/api/v1/public/skills`, `/api/v1/admin/skills` | Public / Administrator |
| GET/POST/PUT/DELETE | `/api/v1/public/education`, `/api/v1/admin/education` | Public / Administrator |
| GET/POST/PUT/DELETE | `/api/v1/public/experience`, `/api/v1/admin/experience` | Public / Administrator |
| POST | `/api/v1/public/contact` | Public, validated and rate-limited |
| GET/PATCH/DELETE | `/api/v1/admin/contact-messages` | Administrator |
| POST/GET/DELETE | `/api/v1/admin/projects/{id}/images`, `/api/v1/public/project-images/{id}` | Administrator / Public |
| POST/GET/DELETE | `/api/v1/admin/cv`, `/api/v1/public/cv` | Administrator / Public |
| GET/PUT/DELETE | `/api/v1/admin/settings` | Administrator |
| GET | `/api/v1/public/settings` | Public |
| GET | `/api/v1/admin/dashboard/stats` | Administrator |
| GET | `/api/v1/admin/activity-logs` | Administrator |

Swagger UI is at `/swagger-ui`; OpenAPI JSON is at `/api-docs`.

The backend has API implementations for these content domains, while the
frontend admin currently covers project management only. Production object
storage and distributed rate limiting still require deployment-specific
implementations; see the root README for the full outstanding work.
