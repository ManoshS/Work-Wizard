# Software Requirements Specification — Defect Tracker & Analyser (DTS)

**Version:** 1.0 (draft for review)
**Date:** 2026-10-20
**Status:** Documentation only — no implementation yet

---

## 1. Introduction

### 1.1 Purpose
The Defect Tracking System (DTS) is a web-based application used across an
organization to log defects against applications/modules (called **components**),
assign them to individuals, and track them to resolution. It adds email
notifications, user maintenance, component-level access control, reporting, and an
**AI agent** that lets users read and update their tickets in natural language.

### 1.2 Scope
In scope: user/component/defect maintenance, search, reports, RBAC, email
notifications, and an MCP server exposing every REST API to a Gemini-backed agent.
Out of scope (for v1): SSO, SLA automation, attachments/file storage, mobile apps.

### 1.3 Definitions
| Term | Meaning |
|------|---------|
| **Defect** | A tracked issue logged against a component. |
| **Component** | An application/module being developed or enhanced. |
| **Originator** | User who created the defect. |
| **Assignee** | User currently responsible for the defect. |
| **Component access** | A grant allowing a user to see/act on a component's defects. |
| **DTS** | This system. **MCP** | Model Context Protocol (agent↔tools). |

### 1.4 Actors
- **Administrator** — manages users and has system-wide access.
- **Component Admin / Project Manager** — creates components, grants access, opens/closes them.
- **User / Developer** — works defects on components they can access.

---

## 2. Actors & Roles

| Capability | Admin | Component Admin | Developer |
|---|---|---|---|
| Create / grant-access / delete users | ✅ | ❌ | ❌ |
| Create component | ✅ | ✅ | ❌ |
| Grant component access to users | ✅ | ✅ (own components) | ❌ |
| Mark component Active / Closed | ✅ | ✅ (own components) | ❌ |
| Create / modify / close defects | ✅ | ✅ (accessible) | ✅ (accessible) |
| Assign defect to another user | ✅ | ✅ (accessible) | ✅ (accessible, assignee must have access) |
| View defects assigned to self | ✅ | ✅ | ✅ |
| Find users / components / defects | ✅ | ✅ | ✅ (defects/components scoped to access) |
| Generate reports | ✅ | ✅ | ✅ (accessible components only) |

**Access rule (core invariant):** a user may only see or act on defects for
components they have been granted access to. Admin bypasses the component check;
all others are filtered by `component_access`.

---

## 3. Functional Requirements

Each requirement lists **actor · precondition · flow · access rule**.

### FR-1 User Maintenance *(Admin)*
Create a user, grant/revoke application access (role), and delete users.
- Precondition: caller is Admin.
- Flow: Admin opens user form → enters username/email/role → saves → user is created (and optionally emailed credentials). Admin can edit role or deactivate/delete.
- Access rule: Admin only.

### FR-2 Component Maintenance *(Admin, Component Admin)*
Create a component, grant component access to users, mark **Active** or **Closed**.
- Precondition: caller is Admin or Component Admin.
- Flow: create component (name, description) → grant access to one or more users → set status Active/Closed.
- Access rule: Component Admin limited to components they created; Admin unrestricted. Closed components reject new defects.

### FR-3 Defect Tracking *(any user with component access)*
Create, assign, modify, and close defects. A defect screen shows **at least**:
Defect Number & Title, Priority, Date Created, Description, Originator, Assignee, Status.
- Precondition: caller has access to the defect's component; component is Active (for create).
- Flow: create defect on a component → system assigns a defect number → set priority/description → assign to a user *who has access to that component* → modify fields / change status → close.
- Access rule: component-access required; assignee must also have access. Every change is recorded in defect history.

### FR-4 Find User *(all roles)*
Search users by username/email/role; display results. Admin sees all; others see
users (e.g., to pick an assignee) subject to the same component-access constraints when assigning.

### FR-5 Find Component *(all roles)*
Search components by name/status; results filtered to components the caller can access (Admin sees all).

### FR-6 Find Defect *(all roles)*
Search defects by number/title/status/priority/assignee/component; results filtered
to the caller's accessible components.

### FR-7 Reports *(all roles)*
Generate defect reports (by component, status, priority, assignee) for the
caller's accessible components only.

### FR-8 User Session Capabilities
A logged-in user can:
- Log in via the first page of the application.
- View defects assigned to them.
- Find defects for components they can access.
- Modify defects and change status.
- Assign defects to other users having access to the component.
- Generate reports for accessible components.

### FR-AI AI Agent *(all roles — on-behalf-of the logged-in user)*
Users converse with a Gemini-backed agent to get and update their tickets
("show my open defects", "assign DEF-1021 to Priya", "set DEF-1009 to Fixed").
- The agent calls DTS functionality **only** through the MCP server, which wraps
  the same REST APIs.
- The agent acts **as the logged-in user**: every tool call carries that user's
  token, so RBAC and component-access checks apply identically. **The agent can
  never do anything the user couldn't do in the UI** — no privilege escalation.

---

## 4. Non-Functional Requirements

- **Security/RBAC** — stateless JWT auth; role checks + component-access checks enforced server-side on every request (never trusted from client or agent).
- **Data isolation** — defect/component queries always filtered by `component_access` except for Admin.
- **Notifications** — email on defect assignment and status change to originator + assignee. *(Open: provider — see ARCHITECTURE §9.)*
- **Auditability** — every defect field change recorded in `defect_history` (who, what, old→new, when).
- **Usability** — login is the entry page; "my assigned defects" is the default landing view.
- **Portability** — containerized (React, Spring Boot, Postgres, MCP server); docker-compose for dev.

---

## 5. Defect Lifecycle

Status state machine (diagram in `ARCHITECTURE.md` §7):
`NEW → ASSIGNED → OPEN → FIXED → VERIFIED → CLOSED`, with **REOPEN** from
FIXED/VERIFIED/CLOSED back to OPEN. Only users with component access (or Admin)
may transition; closing requires FIXED or VERIFIED first.

---

## 6. Data Model Summary

Core entities (full ER diagram in `ARCHITECTURE.md` §3):
- **users** — accounts and roles.
- **components** — applications/modules, with Active/Closed status.
- **component_access** — M:N grant of users ↔ components.
- **defects** — the tracked issues, linked to a component, originator, assignee.
- **defect_history** — audit trail of changes.

Traceability: every FR above maps to entities here and to an endpoint in the
API table (`ARCHITECTURE.md` §4), and every endpoint maps to one MCP tool (§5).
