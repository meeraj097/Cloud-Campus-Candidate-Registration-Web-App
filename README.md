# Cloud Campus Candidate Registration

![Registration CI](https://github.com/meeraj097/Cloud-Campus-Candidate-Registration-Web-App/actions/workflows/ci.yml/badge.svg)

A Java backend and React application for candidate registration. A successful request validates the submitted fields, hashes the password with BCrypt, persists the candidate in PostgreSQL and returns a registration receipt. The unique email constraint protects against duplicate registrations.

```mermaid
flowchart TD
  Browser --> Nginx
  Nginx -->|Static assets| React
  Nginx -->|POST /api/candidates| Spring[Spring Boot API]
  Spring --> Validation
  Validation --> Service[Candidate service]
  Service --> DB[(PostgreSQL)]
```

## Run from a fresh checkout

Install Docker with Compose. Copy `.env.example` to `.env` (PowerShell: `Copy-Item .env.example .env`). Set a local password, then run:

```bash
docker compose up --build -d
curl http://localhost:3000/actuator/health
```

Wait for the health endpoint to return UP. Open http://localhost:3000 and submit a fictional candidate. Stop with `docker compose down`. The named volume keeps the database between runs.

| Input | Purpose |
| --- | --- |
| POSTGRES_PASSWORD | Required local database credential. Compose passes it to both database and API. |
| SPRING_DATASOURCE_URL / USERNAME / PASSWORD | For a standalone backend set the three variables beginning with SPRING_DATASOURCE_ to the JDBC URL, role and password. |

## API and engineering checks

`POST /api/candidates` accepts firstName, lastName, email and password. Expected responses are 201 for a new registration, 400 for invalid fields and 409 for a duplicate email. The response DTO excludes credentials. The frontend and API share an origin through Nginx.

- **Backend:** Java 21, Spring Boot, JPA and Maven. Run `bash mvnw test` inside `backend/`. The unit tests use an H2 test configuration.
- **Frontend:** React, TypeScript and Vite. Run `npm ci && npm run lint && npm run build` inside `frontend/` using Node 24.
- **Integration:** GitHub Actions builds both images, starts PostgreSQL, and checks registration through Nginx. Jenkins builds tagged images for ECR.

## Deployment boundary

The AWS deployment has two companion repositories: [Terraform infrastructure](https://github.com/meeraj097/cloud_campus_terraform) and [Helm and Argo CD delivery](https://github.com/meeraj097/fullstack-devops-application-gitops). Configure the ECR destination for your account, publish versioned images, update chart values, and verify the registration and health endpoints after Argo CD sync.

Before accepting real candidate data, introduce versioned schema migrations in place of Hibernate automatic updates, configure TLS and abuse controls at ingress, review the CORS origins, and establish data retention and restore procedures.
