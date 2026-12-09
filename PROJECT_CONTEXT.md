# MoMento

**MoMento** is a Notion-style minimal Minutes of Meeting (MoM) platform designed for tech clubs and teams.

## Architecture & Tech Stack

- **Backend**: Java 21, Spring Boot 4 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`), Lombok, PostgreSQL (Neon)
- **Frontend**: Next.js, BlockNote, shadcn/ui

## Core Features

- **Multi-Tenant Workspaces**: Communities (`Community`) with role-based memberships (`CommunityMember`).
- **BlockNote Rich Editor**: Structured meeting notes stored as PostgreSQL `JSONB` blocks, supporting custom slash commands:
  - `/attendance`
  - `/action-item`
  - `/decision`
- **Public Read-Only API**: Authenticated via `X-API-Key` (`ApiKey`) for external integrations and club portals.

## Local Development

### Backend (`backend/`)

1. Copy `backend/.env.example` to `backend/.env` and fill in your Neon PostgreSQL credentials (`DB_URL`, `DB_USER`, `DB_PASSWORD`).
2. Run the application from `backend/`:
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
