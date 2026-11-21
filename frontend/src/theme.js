import { createTheme } from '@mantine/core'
import '@fontsource-variable/plus-jakarta-sans'
import '@fontsource/jetbrains-mono/400.css'
import '@fontsource/jetbrains-mono/500.css'

// "Refined corporate blue" — deep navy ink, a single teal accent, Plus Jakarta Sans.
// Custom scales (not stock Mantine indigo) so the app reads as designed, not defaulted.
const navy = [
  '#eef2f8', '#d6e0ee', '#adc0db', '#8099c6', '#5c79b5',
  '#4465a9', '#385aa3', '#2c4a8d', '#24407e', '#17336e',
]
const teal = [
  '#e3faf4', '#c3f0e6', '#89e0cf', '#4dcfb6', '#22c3a3',
  '#0fbc98', '#009d80', '#008c72', '#007a63', '#006651',
]

export const theme = createTheme({
  colors: { navy, teal },
  primaryColor: 'navy',
  primaryShade: { light: 7, dark: 4 },
  defaultRadius: 'lg',
  fontFamily:
    '"Plus Jakarta Sans Variable", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
  fontFamilyMonospace: '"JetBrains Mono", ui-monospace, SFMono-Regular, Menlo, monospace',
  headings: {
    fontFamily: '"Plus Jakarta Sans Variable", sans-serif',
    fontWeight: '700',
    sizes: {
      h1: { fontSize: '1.9rem', lineHeight: '1.2', fontWeight: '800' },
      h2: { fontSize: '1.45rem', lineHeight: '1.25', fontWeight: '700' },
      h3: { fontSize: '1.15rem', lineHeight: '1.3', fontWeight: '700' },
    },
  },
  cursorType: 'pointer',
  components: {
    Card: {
      defaultProps: { withBorder: true, shadow: 'xs', radius: 'lg' },
      styles: { root: { borderColor: 'var(--mantine-color-default-border)' } },
    },
    Paper: { defaultProps: { withBorder: true, radius: 'lg' } },
    Button: { defaultProps: { radius: 'md', fw: 600 } },
    ActionIcon: { defaultProps: { radius: 'md' } },
    TextInput: { defaultProps: { radius: 'md' } },
    PasswordInput: { defaultProps: { radius: 'md' } },
    Textarea: { defaultProps: { radius: 'md' } },
    Select: { defaultProps: { radius: 'md' } },
    Badge: { defaultProps: { radius: 'sm' } },
    Table: { defaultProps: { highlightOnHover: true, verticalSpacing: 'sm' } },
  },
})

// Shared status/priority -> Mantine color maps (badges, kanban, etc.)
// Tuned to sit in the navy/teal world instead of a rainbow.
export const STATUS_COLOR = {
  NEW: 'navy',
  ASSIGNED: 'violet',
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
