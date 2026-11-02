import { useState } from 'react'
import { useNavigate, Navigate } from 'react-router-dom'
import { toast } from 'sonner'
import {
  Center,
  Paper,
  Stack,
  Group,
  ThemeIcon,
  Title,
  Text,
  TextInput,
  PasswordInput,
  Button,
} from '@mantine/core'
import { useAuth } from '../auth/AuthContext'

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
    <Center mih="100vh" bg="gray.0" p="md">
      <Paper withBorder shadow="md" radius="lg" p="xl" w={400}>
        <form onSubmit={submit}>
          <Stack>
            <Group gap="xs">
              <ThemeIcon radius="md" size="lg" variant="filled">
                <Text fw={800} size="sm">
                  D
                </Text>
              </ThemeIcon>
              <Title order={3}>DTS</Title>
            </Group>
            <div>
              <Title order={2}>Sign in</Title>
              <Text c="dimmed" size="sm">
                Defect Tracker &amp; Analyser
              </Text>
            </div>
            <TextInput
              label="Username"
              value={username}
              onChange={(e) => setUsername(e.currentTarget.value)}
              data-autofocus
            />
            <PasswordInput
              label="Password"
              value={password}
              onChange={(e) => setPassword(e.currentTarget.value)}
            />
            <Button type="submit" loading={busy} fullWidth mt="sm">
              Sign in
            </Button>
          </Stack>
        </form>
      </Paper>
    </Center>
  )
}
