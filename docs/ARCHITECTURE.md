# Architecture — Defect Tracker & Analyser (DTS)

**Version:** 1.0 (draft for review) · **Date:** 2026-10-20 · Companion to `SRS.md`

Stack: **Spring Boot** (REST API) · **React** (SPA) · **PostgreSQL** · **Gemini API** (AI) · **MCP server** (wraps REST for the agent).

All diagrams are Mermaid — they render on GitHub and most Markdown viewers.

---

## 1. System Context

```mermaid
flowchart LR
    User([User / Developer / Admin])
    subgraph Client
      React[React SPA<br/>UI + AI chat panel]
    end
    API[Spring Boot REST API<br/>Controller→Service→Repository<br/>Spring Security JWT]
    DB[(PostgreSQL)]
    SMTP[[SMTP / Email]]
    MCP[MCP Server<br/>one tool per REST endpoint]
    Gemini[[Gemini API<br/>function calling]]

    User --> React
    React -->|REST + JWT| API
    React -->|chat prompt + JWT| Gemini
    Gemini <-->|tool calls| MCP
    MCP -->|REST + user JWT| API
    API --> DB
    API --> SMTP
```

**Two paths to the same API.** The UI calls REST directly. The AI chat sends the
prompt to Gemini; Gemini decides which MCP tool to call; the MCP server calls the
**same** REST endpoints carrying **the user's JWT**. No bypass path exists.

---

## 2. Container / Component View

```mermaid
flowchart TB
    subgraph Spring Boot
      direction TB
      SEC[Security Filter<br/>JWT validate + roles]
      CTRL[Controllers<br/>auth / users / components / access / defects / reports]
      SVC[Services<br/>business rules + component-access checks]
      REPO[Repositories<br/>Spring Data JPA]
      NOTIF[Notification Service<br/>email on assign / status change]
      SEC --> CTRL --> SVC --> REPO
      SVC --> NOTIF
    end
    REPO --> DB[(PostgreSQL)]
    NOTIF --> SMTP[[SMTP]]
    MCP[MCP Server] -->|HTTP + JWT| SEC
    React -->|HTTP + JWT| SEC
```

Role checks sit at the controller (method security); **component-access checks
live in the service layer** so both the UI and the MCP path are protected by the
same code. The MCP server is a separate process — it holds no business logic, it
only translates tool calls into authenticated REST calls.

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
      bigint created_by FK
    }
    COMPONENT_ACCESS {
      bigint user_id FK
      bigint component_id FK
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

`component_access` is the M:N join that enforces the core invariant: non-admins
only see defects/components reachable through a row here.

---

## 4. API Surface

The REST contract. The MCP server (§5) mirrors this **1:1** — one tool per row.
Role/access column shows who may call it (component-scoped rows also run the
`component_access` check in the service layer).

| # | Method | Path | Purpose | Access |
|---|--------|------|---------|--------|
| 1 | POST | `/api/auth/login` | Login, returns JWT | public |
| 2 | POST | `/api/auth/refresh` | Refresh token | authenticated |
| 3 | POST | `/api/users` | Create user | Admin |
| 4 | GET | `/api/users` | Find users (filter: q, role) | all (FR-4) |
| 5 | GET | `/api/users/{id}` | Get user | all |
| 6 | PUT | `/api/users/{id}` | Update user / role | Admin |
| 7 | DELETE | `/api/users/{id}` | Delete / deactivate user | Admin |
| 8 | POST | `/api/components` | Create component | Admin, Comp-Admin |
| 9 | GET | `/api/components` | Find components (filter: q, status) | all (scoped) |
| 10 | GET | `/api/components/{id}` | Get component | access-scoped |
| 11 | PUT | `/api/components/{id}/status` | Mark Active/Closed | Admin, Comp-Admin(own) |
| 12 | POST | `/api/components/{id}/access` | Grant access to a user | Admin, Comp-Admin(own) |
| 13 | DELETE | `/api/components/{id}/access/{userId}` | Revoke access | Admin, Comp-Admin(own) |
| 14 | POST | `/api/defects` | Create defect | access-scoped |
| 15 | GET | `/api/defects` | Find defects (filter: number,status,priority,assignee,component) | access-scoped (FR-6) |
| 16 | GET | `/api/defects/{id}` | Get defect | access-scoped |
| 17 | PUT | `/api/defects/{id}` | Modify defect fields | access-scoped |
| 18 | PUT | `/api/defects/{id}/status` | Change status (lifecycle) | access-scoped |
| 19 | PUT | `/api/defects/{id}/assignee` | Assign to user w/ access | access-scoped |
| 20 | GET | `/api/defects/assigned-to-me` | My assigned defects | authenticated (FR-8) |
| 21 | GET | `/api/defects/{id}/history` | Audit trail | access-scoped |
| 22 | GET | `/api/reports/defects` | Defect report (group by status/priority/component) | access-scoped (FR-7) |

---

## 5. MCP Server Design

**Why MCP (not direct Gemini function-calling):** the user asked for an MCP server,
and it earns its keep — the tool catalog is reusable by *any* MCP client (Claude
Desktop, IDEs, other agents), and it keeps AI concerns out of the Spring Boot
codebase. The MCP server is a thin translator: no business logic, no DB access.

**Mapping.** Each API row above becomes one MCP tool, e.g.:

| MCP tool | Calls | Input schema (summary) |
|---|---|---|
| `find_defects` | GET `/api/defects` | `{ number?, status?, priority?, assignee?, component? }` |
| `get_defect` | GET `/api/defects/{id}` | `{ id }` |
| `update_defect` | PUT `/api/defects/{id}` | `{ id, title?, priority?, description? }` |
| `change_defect_status` | PUT `/api/defects/{id}/status` | `{ id, status }` |
| `assign_defect` | PUT `/api/defects/{id}/assignee` | `{ id, assigneeId }` |
| `my_defects` | GET `/api/defects/assigned-to-me` | `{}` |
| `find_components` | GET `/api/components` | `{ q?, status? }` |
| `find_users` | GET `/api/users` | `{ q?, role? }` |
| `defect_report` | GET `/api/reports/defects` | `{ groupBy?, component? }` |

(Admin-only tools — create/delete user, grant access — are exposed too but the REST
layer rejects them unless the caller's token is Admin.)

**Request loop:**

```mermaid
sequenceDiagram
    actor U as User
    participant R as React chat
    participant G as Gemini
    participant M as MCP Server
    participant A as Spring Boot API
    U->>R: "assign DEF-1021 to Priya"
    R->>G: prompt + available tools + user JWT
    G->>M: tool call find_users{q:"Priya"}
    M->>A: GET /api/users?q=Priya  (user JWT)
    A-->>M: [{id:42,...}]
    M-->>G: result
    G->>M: tool call assign_defect{id:"1021",assigneeId:42}
    M->>A: PUT /api/defects/1021/assignee (user JWT)
    A-->>M: 200 / 403 if no access
    M-->>G: result
    G-->>R: "Done — DEF-1021 assigned to Priya"
    R-->>U: reply
```

**Auth passthrough:** the user's JWT flows React → Gemini call context → MCP →
REST. If the user lacks access, the REST layer returns 403 and the agent reports
that back — it cannot escalate.

---

## 6. Auth & Access Control

- **Login** issues a short-lived JWT (sub = user id, claim = role). `/api/auth/refresh` renews it.
- **Role checks** at controllers via Spring Security method security (`@PreAuthorize`).
- **Component-access checks** in the service layer: for any defect/component
  operation, the service verifies a `component_access` row (or Admin) before
  reading/writing. This is the single chokepoint both UI and MCP go through.
- **On-behalf-of:** the agent never has its own privileges — it only ever carries
  the logged-in user's token, so §2's checks apply unchanged. No service account
  with elevated rights is used for user-initiated actions.

---

## 7. Defect Lifecycle State Machine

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

Transitions require component access (or Admin). `close` is only valid from FIXED
or VERIFIED.

---

## 8. Deployment (Dev)

```mermaid
flowchart LR
    subgraph docker-compose
      FE[react<br/>static build / nginx]
      BE[spring-boot<br/>:8080]
      MC[mcp-server<br/>:7000]
      PG[(postgres<br/>:5432)]
    end
    FE --> BE
    MC --> BE
    BE --> PG
```

One docker-compose for local dev. No k8s/CI until the build phase asks for it.

---

## 9. Tech Decisions & Open Questions

Decided (with user):
- AI reaches the API via a **standalone MCP server wrapping REST** (not direct function-calling).
- **JWT + Spring Security**, role + component-level access.

Open — to settle at build start:
1. **Email provider** — SMTP relay vs. a service (SES/SendGrid)? Async send?
2. **Gemini specifics** — model version + how React bridges Gemini function-calls to MCP (Gemini doesn't speak MCP natively; needs a small adapter in React/backend that forwards Gemini tool-calls to the MCP server).
3. **MCP transport** — stdio (local clients) vs. HTTP/SSE (served to the web app). The web chat needs HTTP/SSE.
4. **Defect number scheme** — per-component sequence (`COMP-1001`) vs. global.
5. **Soft vs. hard user delete** — FR-1 says "delete"; audit history favors deactivate.
