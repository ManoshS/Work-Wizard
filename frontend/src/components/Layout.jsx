import { NavLink as RouterNavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import {
  AppShell,
  Group,
  Text,
  NavLink,
  Avatar,
  Stack,
  Button,
  ThemeIcon,
  Box,
} from '@mantine/core'
import { useAuth } from '../auth/AuthContext'
import AgentChat from './AgentChat'

const NAV = [
  { to: '/', label: 'Dashboard', end: true },
  { to: '/defects', label: 'Defects' },
  { to: '/components', label: 'Components' },
  { to: '/users', label: 'Users', role: 'ADMIN' },
]

export default function Layout() {
  const { user, logout } = useAuth()
  const loc = useLocation()
  const nav = useNavigate()
  const items = NAV.filter((n) => !n.role || n.role === user?.role)

  return (
    <AppShell navbar={{ width: 240, breakpoint: 0 }} padding="lg">
      <AppShell.Navbar p="md">
        <Group gap="xs" mb="lg" px="xs">
          <ThemeIcon radius="md" size="lg" variant="filled">
            <Text fw={800} size="sm">
              D
            </Text>
          </ThemeIcon>
          <Text fw={700} size="lg">
            DTS
          </Text>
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
              />
            )
          })}
        </Stack>

        <Box>
          <Group gap="sm" px="xs" mb="sm">
            <Avatar radius="xl" color="indigo">
              {user?.username?.[0]?.toUpperCase()}
            </Avatar>
            <div>
              <Text size="sm" fw={600}>
                {user?.username}
              </Text>
              <Text size="xs" c="dimmed">
                {user?.role}
              </Text>
            </div>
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

      <AppShell.Main bg="gray.0">
        <Outlet />
      </AppShell.Main>

      <AgentChat />
    </AppShell>
  )
}
