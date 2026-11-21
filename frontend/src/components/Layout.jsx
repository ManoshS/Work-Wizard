import { NavLink as RouterNavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import {
  AppShell,
  Group,
  Text,
  NavLink,
  Avatar,
  Stack,
  Button,
  Box,
  Badge,
  ActionIcon,
  Tooltip,
  useMantineColorScheme,
} from '@mantine/core'
import { useAuth } from '../auth/AuthContext'
import AgentChat from './AgentChat'

const NAV = [
  { to: '/', label: 'Dashboard', end: true },
  { to: '/defects', label: 'Defects' },
  { to: '/components', label: 'Components' },
  { to: '/users', label: 'Users', role: 'ADMIN' },
]

// Minimal geometric mark — stacked chevrons suggesting a tracked pipeline.
function Logo() {
  return (
    <svg width="34" height="34" viewBox="0 0 34 34" fill="none" aria-hidden>
      <rect width="34" height="34" rx="9" fill="var(--mantine-color-navy-7)" />
      <path d="M10 12.5 L17 16 L24 12.5" stroke="var(--mantine-color-teal-4)" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M10 17 L17 20.5 L24 17" stroke="#ffffff" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" opacity="0.9" />
      <path d="M10 21.5 L17 25 L24 21.5" stroke="var(--mantine-color-teal-4)" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" opacity="0.6" />
    </svg>
  )
}

function SunIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden>
      <circle cx="12" cy="12" r="4.2" /><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
    </svg>
  )
}

function MoonIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden>
      <path d="M21 12.8A8.5 8.5 0 1 1 11.2 3a6.6 6.6 0 0 0 9.8 9.8Z" />
    </svg>
  )
}

export default function Layout() {
  const { user, logout } = useAuth()
  const loc = useLocation()
  const nav = useNavigate()
  const { colorScheme, toggleColorScheme } = useMantineColorScheme()
  const dark = colorScheme === 'dark'
  const items = NAV.filter((n) => !n.role || n.role === user?.role)

  return (
    <AppShell navbar={{ width: 256, breakpoint: 0 }} padding="lg">
      <AppShell.Navbar p="md">
        <Group gap="sm" mb="xl" px="xs" mt={4} wrap="nowrap">
          <Logo />
          <div>
            <Text fw={800} size="lg" lh={1} style={{ letterSpacing: '-0.02em' }}>
              DTS
            </Text>
            <Text size="10px" c="dimmed" fw={600} tt="uppercase" style={{ letterSpacing: '0.08em' }}>
              Defect Tracker
            </Text>
          </div>
        </Group>

        <Stack gap={4} style={{ flex: 1 }}>
          {items.map((n) => {
            const active = n.end
              ? loc.pathname === n.to
              : loc.pathname.startsWith(n.to)
            return (
              <NavLink
                key={n.to}
                component={RouterNavLink}
                to={n.to}
                end={n.end}
                label={n.label}
                active={active}
                variant="light"
                styles={{
                  root: {
                    borderRadius: 'var(--mantine-radius-md)',
                    fontWeight: 600,
                    borderLeft: active
                      ? '3px solid var(--mantine-color-teal-5)'
                      : '3px solid transparent',
                  },
                }}
              />
            )
          })}
        </Stack>

        <Box>
          <Group
            gap="sm"
            px="xs"
            py="xs"
            mb="sm"
            wrap="nowrap"
            style={{
              borderRadius: 'var(--mantine-radius-md)',
              background: 'var(--mantine-color-default-hover)',
            }}
          >
            <Avatar radius="xl" color="navy" variant="filled">
              {user?.username?.[0]?.toUpperCase()}
            </Avatar>
            <div style={{ flex: 1, minWidth: 0 }}>
              <Text size="sm" fw={700} truncate>
                {user?.username}
              </Text>
              <Badge size="xs" variant="light" color="teal" radius="sm">
                {user?.role}
              </Badge>
            </div>
            <Tooltip label={dark ? 'Light mode' : 'Dark mode'} position="top">
              <ActionIcon variant="subtle" color="gray" onClick={toggleColorScheme} aria-label="Toggle color scheme">
                {dark ? <SunIcon /> : <MoonIcon />}
              </ActionIcon>
            </Tooltip>
          </Group>
          <Button
            variant="default"
            fullWidth
            onClick={() => {
              logout()
              nav('/login', { replace: true })
            }}
          >
            Log out
          </Button>
        </Box>
      </AppShell.Navbar>

      <AppShell.Main>
        <Box className="app-bg" style={{ margin: 'calc(-1 * var(--mantine-spacing-lg))', padding: 'var(--mantine-spacing-lg)', minHeight: '100vh' }}>
          <Outlet />
        </Box>
      </AppShell.Main>

      <AgentChat />
    </AppShell>
  )
}
