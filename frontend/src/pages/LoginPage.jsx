import { useState } from 'react'
import { useNavigate, Navigate } from 'react-router-dom'
import { toast } from 'sonner'
import {
  Paper,
  Stack,
  Group,
  Title,
  Text,
  TextInput,
  PasswordInput,
  Button,
  Box,
} from '@mantine/core'
import { useAuth } from '../auth/AuthContext'

function Logo({ size = 40 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 34 34" fill="none" aria-hidden>
      <rect width="34" height="34" rx="9" fill="var(--mantine-color-teal-4)" />
      <path d="M10 12.5 L17 16 L24 12.5" stroke="var(--mantine-color-navy-9)" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M10 17 L17 20.5 L24 17" stroke="#ffffff" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" opacity="0.92" />
      <path d="M10 21.5 L17 25 L24 21.5" stroke="var(--mantine-color-navy-9)" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" opacity="0.55" />
    </svg>
  )
}

export default function LoginPage() {
  const { user, login } = useAuth()
  const nav = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to="/" replace />

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    try {
      await login(username, password)
      nav('/', { replace: true })
    } catch (err) {
      toast.error(err.userMessage || 'Login failed')
    } finally {
      setBusy(false)
    }
  }

  return (
    <Box style={{ display: 'grid', gridTemplateColumns: 'minmax(0, 1fr)', minHeight: '100vh' }} className="login-grid">
      {/* Brand panel — hidden on small screens via the media query below */}
      <Box
        visibleFrom="md"
        style={{
          position: 'relative',
          overflow: 'hidden',
          padding: '48px',
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          background:
            'radial-gradient(900px 500px at 80% -10%, rgba(34,195,163,0.28), transparent 60%), linear-gradient(160deg, var(--mantine-color-navy-9), var(--mantine-color-navy-7))',
          color: '#fff',
        }}
      >
        {/* faint grid texture */}
        <div
          aria-hidden
          style={{
            position: 'absolute', inset: 0, opacity: 0.12,
            backgroundImage:
              'linear-gradient(rgba(255,255,255,0.4) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,0.4) 1px, transparent 1px)',
            backgroundSize: '44px 44px',
            maskImage: 'radial-gradient(circle at 30% 20%, black, transparent 75%)',
          }}
        />
        <Group gap="sm" style={{ position: 'relative' }}>
          <Logo />
          <Text fw={800} size="xl" style={{ letterSpacing: '-0.02em' }}>DTS</Text>
        </Group>

        <Stack gap="md" style={{ position: 'relative', maxWidth: 420 }}>
          <Title order={1} style={{ fontSize: '2.4rem', lineHeight: 1.1, color: '#fff' }}>
            Track every defect
            <br />from report to resolved.
          </Title>
          <Text size="md" style={{ color: 'rgba(255,255,255,0.78)' }}>
            Role-based access, a server-enforced lifecycle, and an AI assistant
            that acts as you — never beyond your permissions.
          </Text>
        </Stack>

        <Group gap="xl" style={{ position: 'relative' }}>
          {[
            ['6', 'lifecycle states'],
            ['RBAC', 'enforced server-side'],
            ['AI', 'MCP-driven agent'],
          ].map(([k, v]) => (
            <div key={v}>
              <Text fw={800} size="lg" style={{ color: 'var(--mantine-color-teal-3)' }}>{k}</Text>
              <Text size="xs" style={{ color: 'rgba(255,255,255,0.65)' }}>{v}</Text>
            </div>
          ))}
        </Group>
      </Box>

      {/* Sign-in panel */}
      <Box
        className="app-bg"
        style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '24px' }}
      >
        <Paper withBorder shadow="md" radius="lg" p="xl" w={400} maw="100%">
          <form onSubmit={submit}>
            <Stack gap="lg">
              <Group gap="xs" hiddenFrom="md">
                <Logo size={32} />
                <Text fw={800} size="lg">DTS</Text>
              </Group>
              <div>
                <Title order={2}>Welcome back</Title>
                <Text c="dimmed" size="sm" mt={4}>
                  Sign in to your Defect Tracker workspace
                </Text>
              </div>
              <TextInput
                label="Username"
                placeholder="admin"
                value={username}
                onChange={(e) => setUsername(e.currentTarget.value)}
                data-autofocus
                size="md"
              />
              <PasswordInput
                label="Password"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.currentTarget.value)}
                size="md"
              />
              <Button type="submit" loading={busy} fullWidth size="md" mt="xs">
                Sign in
              </Button>
            </Stack>
          </form>
        </Paper>
      </Box>
    </Box>
  )
}
