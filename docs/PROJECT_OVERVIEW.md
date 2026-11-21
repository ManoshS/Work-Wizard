# Fullstack Development — Assignment 1

**Team members:**
- Manosh S &nbsp;·&nbsp; BITS ID: 2025SL70037
- Krishna Nand Kumar &nbsp;·&nbsp; BITS ID: 2025SL70012

## DTS — Project Overview

**Defect Tracking System** — a full-stack defect tracker with role-based access
control, a server-enforced defect lifecycle, email notifications, and a
Gemini-powered **AI assistant** that drives the app via spec-compliant **MCP** tools.

---

## 1. SRS (Software Requirements Specification)

### Purpose & scope
A web app to log defects against **components** (applications/modules), assign them
to users, and track them to resolution — with RBAC, email notifications,
component-level access control, reporting, and a natural-language AI agent.

Out of scope (v1): SSO, SLA automation, attachments, mobile apps.

### Actors & roles
| Capability | Admin | Component Admin | Developer |
|---|:--:|:--:|:--:|
| Create / update / delete users | ✅ | ❌ | ❌ |
| Create component | ✅ | ✅ | ❌ |
| Grant component access | ✅ | ✅ (own) | ❌ |
| Mark component Active / Closed | ✅ | ✅ (own) | ❌ |
| Create / modify / close defects | ✅ | ✅ (accessible) | ✅ (accessible) |
| Assign defect (assignee needs access) | ✅ | ✅ | ✅ |
| Find users / components / defects | ✅ | ✅ | ✅ (scoped) |
| Generate reports | ✅ | ✅ | ✅ (scoped) |

**Core invariant:** a non-admin may only see or act on defects for components they
have a `component_access` grant to. Admin bypasses the check; everyone else is filtered.

### Functional requirements
- **FR-1 User maintenance** (Admin) — create/update/deactivate users, set role.
- **FR-2 Component maintenance** (Admin, Comp-Admin) — create, grant access, Active/Closed. Closed components reject new defects.
- **FR-3 Defect tracking** (access-scoped) — create → assign → modify → change status → close. Every change recorded in history.
- **FR-4/5/6 Find** users / components / defects — results scoped to the caller's access.
- **FR-7 Reports** — group defects by status/priority/component, scoped to accessible components.
- **FR-8 Session** — login is the entry page; "my assigned defects" is the default landing view.
- **FR-AI Agent** — converse in natural language ("show my open defects", "assign DEF-1021 to Priya"). The agent acts **as the logged-in user** — same token, same RBAC — so it can never do what the user couldn't.

### Non-functional
Stateless JWT auth · server-side role + access checks on every request · email on
assign/status-change · full audit trail in `defect_history` · containerizable.

---

## 2. Architecture

### System context
```mermaid
flowchart LR
    User([User / Developer / Admin])
    React[React SPA<br/>UI + AI chat panel]
    API[Spring Boot REST API<br/>Controller → Service → Repository<br/>Spring Security JWT]
    DB[(PostgreSQL)]
    SMTP[[SMTP / Email]]
    MCP[MCP Server<br/>Spring AI, one tool per endpoint]
    Gemini[[Gemini API<br/>function calling]]

    User --> React
    React -->|REST + JWT| API
    React -->|chat prompt + JWT| Gemini
    Gemini <-->|tool calls| MCP
    MCP -->|REST + user JWT| API
    API --> DB
    API --> SMTP
```

**Two paths, one API.** The UI calls REST directly. The AI chat sends the prompt to
Gemini; Gemini picks an MCP tool; the MCP server calls the **same** REST endpoints
carrying **the user's JWT**. No bypass path exists.

### Layering
```mermaid
flowchart TB
    SEC[Security Filter<br/>JWT validate + roles] --> CTRL[Controllers<br/>auth / users / components / defects / reports / agent]
    CTRL --> SVC[Services<br/>business rules + component-access checks]
    SVC --> REPO[Repositories<br/>Spring Data JPA]
    SVC --> NOTIF[Notification Service<br/>email on assign / status change]
    REPO --> DB[(PostgreSQL)]
    NOTIF --> SMTP[[SMTP]]
```

Role checks sit at the controller (Spring Security). **Component-access checks live
in the service layer** — the single chokepoint both the UI and MCP paths pass through.
The AI/MCP code lives under `backend/.../ai/` and exposes the same services as tools;
it holds no business logic of its own.

### Defect lifecycle
```mermaid
stateDiagram-v2
    [*] --> NEW
    NEW --> ASSIGNED: assign
    ASSIGNED --> OPEN: start work
    OPEN --> FIXED: fix
    FIXED --> VERIFIED: verify
    VERIFIED --> CLOSED: close
    FIXED --> OPEN: reopen
    VERIFIED --> OPEN: reopen
    CLOSED --> OPEN: reopen
    CLOSED --> [*]
```
`close` is valid only from FIXED or VERIFIED. Transitions require component access (or Admin).

---

## 3. ER Diagram

```mermaid
erDiagram
    USERS ||--o{ COMPONENT_ACCESS : "granted"
    COMPONENTS ||--o{ COMPONENT_ACCESS : "grants"
    COMPONENTS ||--o{ DEFECTS : "has"
    USERS ||--o{ DEFECTS : "originates"
    USERS ||--o{ DEFECTS : "assigned"
    DEFECTS ||--o{ DEFECT_HISTORY : "logs"
    USERS ||--o{ DEFECT_HISTORY : "changed_by"

    USERS {
      bigint id PK
      varchar username UK
      varchar email UK
      varchar password_hash
      varchar role "ADMIN|COMPONENT_ADMIN|DEVELOPER"
      boolean active
    }
    COMPONENTS {
      bigint id PK
      varchar name UK
      varchar description
      varchar status "ACTIVE|CLOSED"
      bigint created_by
    }
    COMPONENT_ACCESS {
      bigint user_id PK,FK
      bigint component_id PK,FK
      varchar access_level "READ|WRITE"
    }
    DEFECTS {
      bigint id PK
      varchar defect_number UK
      varchar title
      varchar priority "LOW|MEDIUM|HIGH|CRITICAL"
      varchar status "NEW|ASSIGNED|OPEN|FIXED|VERIFIED|CLOSED"
      text description
      timestamp date_created
      bigint originator_id FK
      bigint assignee_id FK
      bigint component_id FK
    }
    DEFECT_HISTORY {
      bigint id PK
      bigint defect_id FK
      bigint changed_by FK
      varchar field
      varchar old_value
      varchar new_value
      timestamp changed_at
    }
```

`component_access` is the M:N join (composite PK `user_id + component_id`) enforcing
the core invariant: non-admins reach defects/components only through a row here.
Matches the JPA entities under `backend/.../domain/`.

---

## 4. Tech Stack

| Layer | Technology |
|---|---|
| Backend runtime | **Java 21**, **Spring Boot 4.1.1** |
| Web | Spring MVC (`spring-boot-starter-webmvc`) |
| Persistence | Spring Data JPA + Hibernate → **PostgreSQL** |
| Security | Spring Security + **JWT** (jjwt 0.12.6) |
| AI / Agent | **Spring AI 2.0.2**, MCP server (webmvc), **Gemini** (`gemini-2.5-flash`) |
| API docs | springdoc-openapi (Swagger UI) |
| Boilerplate | Lombok |
| Frontend | **React 19**, Vite, Mantine, React Query |
| Dev DB bootstrap | `ddl-auto=update` + `DataSeeder` (seeds admin) |

Backend `:8080` · Frontend `:5173` (proxies `/api` → `:8080`) · Swagger at `/swagger-ui.html`.

---

## 5. Spring Dependencies (`backend/pom.xml`)

Parent: `spring-boot-starter-parent` **4.1.1**. BOM: `spring-ai-bom` **2.0.2**.

| Dependency | Why it's here |
|---|---|
| `spring-boot-starter-data-jpa` | JPA/Hibernate repositories, entity mapping |
| `spring-boot-starter-security` | Authentication, authorization, method security |
| `spring-boot-starter-webmvc` | REST controllers (Spring MVC) |
| `spring-boot-starter-validation` | Bean Validation on request DTOs |
| `spring-ai-starter-mcp-server-webmvc` | Exposes backend capabilities as spec-compliant MCP tools for the AI agent |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` (0.12.6) | Issue & verify JWTs (impl + jackson at runtime scope) |
| `springdoc-openapi-starter-webmvc-ui` (2.8.14) | OpenAPI spec + Swagger UI |
| `postgresql` (runtime) | PostgreSQL JDBC driver |
| `lombok` (optional) | Getters/setters on entities & DTOs |
| `spring-boot-devtools` (runtime, optional) | Hot reload in dev |
| `*-data-jpa-test`, `*-security-test`, `*-webmvc-test` (test) | Slice tests for persistence, security, web |

**Build plugins:** `spring-boot-maven-plugin` (packaging/run) and
`maven-compiler-plugin` wired with the Lombok annotation processor for both
`compile` and `test-compile`.
