import { createTheme } from '@mantine/core'

// Professional indigo/slate theme — Linear/Jira-like.
export const theme = createTheme({
  primaryColor: 'indigo',
  primaryShade: 6,
  defaultRadius: 'md',
  fontFamily:
    '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Inter, sans-serif',
  headings: { fontWeight: '600' },
  cursorType: 'pointer',
  components: {
    Card: { defaultProps: { withBorder: true, shadow: 'sm', radius: 'md' } },
    Paper: { defaultProps: { withBorder: true, radius: 'md' } },
    Button: { defaultProps: { radius: 'md' } },
    Table: { defaultProps: { highlightOnHover: true, verticalSpacing: 'sm' } },
  },
})

// Shared status/priority -> Mantine color maps (badges, kanban, etc.)
export const STATUS_COLOR = {
  NEW: 'indigo',
  ASSIGNED: 'grape',
  OPEN: 'orange',
  FIXED: 'cyan',
  VERIFIED: 'teal',
  CLOSED: 'gray',
  ACTIVE: 'teal',
}

export const PRIORITY_COLOR = {
  LOW: 'gray',
  MEDIUM: 'blue',
  HIGH: 'orange',
  CRITICAL: 'red',
}
