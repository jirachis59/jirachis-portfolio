# Database

PostgreSQL is the runtime database. Flyway migrations are stored only in this
directory and are copied into the backend package during Maven resource
processing.

Local development:

```powershell
docker compose up -d postgres
```

Run migrations automatically when the Spring Boot application starts.
