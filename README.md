# DTS — Defect Tracking System

A full-stack defect tracker with role-based access control, a server-enforced
defect lifecycle, and an **AI assistant** (Gemini-powered) that performs actions
on your behalf. Backend capabilities are also exposed as spec-compliant **MCP** tools.

- **Backend** — Spring Boot 4.1.1, Java 21, PostgreSQL, JWT auth
- **Frontend** — React 19, Vite, Mantine, React Query

---

## Prerequisites

- **Java 21** (JDK)
- **Node.js 20+** and npm
- **PostgreSQL 14+** running on `localhost:5432`
- A **Gemini API key** (for the AI assistant) — https://aistudio.google.com/apikey

Maven is not required globally; the backend ships with the `./mvnw` wrapper.

---

## 1. Database

Create the database the backend expects (defaults: db `dts`, user `postgres`, password `postgres`):

```bash
createdb dts
# or: psql -U postgres -c "CREATE DATABASE dts;"
```

Tables are created automatically on first run (`spring.jpa.hibernate.ddl-auto=update`).
Override the connection with `DB_URL`, `DB_USER`, `DB_PASSWORD` if your setup differs.

---

## 2. Backend

```bash
cd backend
GEMINI_API_KEY=your-key-here ./mvnw spring-boot:run
```

Runs on **http://localhost:8080**. On first start it seeds an admin account:

| Username | Password   | Role  |
|----------|------------|-------|
| `admin`  | `admin123` | ADMIN |

### Environment variables

| Variable             | Default                              | Notes                                      |
|----------------------|--------------------------------------|--------------------------------------------|
| `GEMINI_API_KEY`     | *(set your own)*                     | Required for the AI assistant              |
| `JWT_SECRET`         | dev default (change for shared/prod) | Signing key for JWTs                        |
| `DB_URL`             | `jdbc:postgresql://localhost:5432/dts` |                                          |
| `DB_USER` / `DB_PASSWORD` | `postgres` / `postgres`         |                                            |
| `SEED_ADMIN_USER` / `SEED_ADMIN_PASSWORD` | `admin` / `admin123` | Initial admin, created only if none exists |
| `GEMINI_MODEL`       | `gemini-2.5-flash`                   |                                            |

> **Security:** do not commit a real `GEMINI_API_KEY` or a production `JWT_SECRET`.
> Pass them via environment variables as shown above.

API docs (Swagger UI): http://localhost:8080/swagger-ui.html

---

## 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Runs on **http://localhost:5173** (or the next free port, e.g. 5174). The dev
server proxies `/api` to the backend on `:8080`, so start the backend first.

Open the app, sign in as `admin` / `admin123`, and use the floating **DTS Assistant**
button (bottom-right) to drive the app in natural language — it shows each tool it runs.

### Production build

```bash
npm run build     # outputs to dist/
npm run preview   # serve the build locally
```

---

## Quick start (two terminals)

```bash
# terminal 1 — backend
cd backend && GEMINI_API_KEY=your-key ./mvnw spring-boot:run

# terminal 2 — frontend
cd frontend && npm install && npm run dev
```

Then visit the frontend URL printed by Vite and log in with `admin` / `admin123`.

---

## Further reading

- `docs/ARCHITECTURE.md` — system design, RBAC, defect lifecycle
- `docs/SRS.md` — requirements
