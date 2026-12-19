# Jirachis Adisu — Premium Portfolio

A responsive, recruiter-focused personal portfolio built with Next.js 16, React 19, TypeScript, Tailwind CSS 4, Motion, and Lucide React.

<<<<<<< HEAD
## Public portfolio (Windows PowerShell)

```powershell
Set-Location .\frontend
npm.cmd install
npm.cmd run dev
```

Open http://localhost:3000.

The existing public portfolio design, copy, images, and current project cards are
preserved. When the backend is available, the homepage loads profile, projects,
skills, education, and experience from its public APIs; the existing content is
retained as a fallback when a request fails. The contact form submits to the
backend contact endpoint, and the CV link uses the uploaded CV when available.

## Run the full local platform

Copy `.env.example` to `.env`. Before starting, replace the example values with
a strong PostgreSQL password, a random `JWT_SECRET` of at least 64 characters,
and an administrator email/password (12–72 characters). Then run the full
platform from the repository root:

```powershell
Copy-Item .env.example .env
# Edit .env first; never commit it.
docker compose up --build
```

Open http://localhost:3000. The administrator login is at
http://localhost:3000/login. Compose connects the backend to PostgreSQL using
the internal `postgres` hostname; `DB_URL` in `.env.example` is the localhost
address for running the backend directly on your host.

The backend requires Java 25 when run outside Docker. PostgreSQL is the
runtime database. Flyway loads its single migration source from
`database/migrations/`; H2 is used only for automated tests. Do not commit
`.env`.

The backend currently includes:

- Cookie-based JWT administrator sign-in and sign-out, CSRF protection, and
  role-protected administrator endpoints.
- Project and category management, with public published-project search and
  pagination.
- Profile, skills, education, and experience APIs.
- Public contact submission with validation and rate limiting, plus an
  administrator inbox and message status management.
- Project image and CV upload/download/delete endpoints with signature-based
  type checks and size limits.
- Website settings, dashboard statistics, and administrator activity logs.
- OpenAPI documentation at `/swagger-ui` and `/api-docs`.
- A PostgreSQL schema migration for the portfolio's domain data, stored in the
  central `database/migrations/` directory.

The admin frontend supports sign-in, project CRUD and publishing, dashboard
statistics and recent activity, and management screens for the profile,
categories, skills, education, experience, contact messages, project images,
CV, website settings, and activity logs. The public portfolio also supports
project search and category/technology filters, project detail pages, and
configurable theme and SEO metadata.

## Frontend production build

```powershell
Set-Location .\frontend
npm.cmd run build
npm.cmd run start
```

## Included

- Premium light visual direction with blue accents
- Supplied profile photograph at `public/jirachis-adisu.webp`
- Responsive navigation and mobile menu
- About, skills, projects, education, and contact sections
- Verified GitHub repositories and LinkedIn/email links
- Motion-powered hero entrance and hover interactions
- SEO metadata and accessibility-minded markup

## Remaining platform work

The backend and public site are an initial working platform, not yet a complete
production deployment. Remaining work includes automated media lifecycle/API
coverage, production object storage, distributed rate limiting, PostgreSQL
migration verification against a live database,
deployment configuration, and CI/CD. The current rate limiter is process-local
and local disk storage is used for uploads; neither is suitable for a
multi-instance production deployment without replacement/configuration.

## Before publishing

1. Upload a real CV PDF through the administrator media API before enabling the
   public CV download; otherwise the buttons continue to open the existing
   email-request fallback.
2. Add project screenshots and live demo URLs only when you have verified ones.
3. Confirm the education wording and add dates only if accurate.
4. Replace `https://example.com` in `app/layout.tsx` with your final deployed domain after deployment.
5. Contact submissions are stored in the backend inbox; configure a separate
   server-side email service if email notifications are required.
=======

>>>>>>> 17750e5dd15af7d1c546aa7fce095e78ef56854d
