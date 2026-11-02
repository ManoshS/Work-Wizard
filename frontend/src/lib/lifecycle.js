// Client replica of the server lifecycle in
// backend/src/main/java/com/workWizard/backend/domain/DefectStatus.java.
// Keep in sync with that file. The server is still the source of truth
// (invalid transitions return HTTP 400); this only drives UX (dimming columns,
// rendering legal status buttons).

export const STATUSES = ['NEW', 'ASSIGNED', 'OPEN', 'FIXED', 'VERIFIED', 'CLOSED']

export const ALLOWED = {
  NEW: ['ASSIGNED'],
  ASSIGNED: ['OPEN'],
  OPEN: ['FIXED'],
  FIXED: ['VERIFIED', 'OPEN'],
  VERIFIED: ['CLOSED', 'OPEN'],
  CLOSED: ['OPEN'],
}

// Same-status is a server no-op (returns 200), so treat it as "allowed" for drops.
export const canMove = (from, to) => from === to || (ALLOWED[from] || []).includes(to)

export const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']
export const ROLES = ['ADMIN', 'COMPONENT_ADMIN', 'DEVELOPER']
export const COMPONENT_STATUSES = ['ACTIVE', 'CLOSED']
export const ACCESS_LEVELS = ['READ', 'WRITE']
