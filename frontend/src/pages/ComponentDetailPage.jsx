import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import {
  Group,
  Button,
  Grid,
  Card,
  Title,
  Text,
  Select,
  Stack,
  Center,
  Loader,
} from '@mantine/core'
import {
  useComponent,
  useChangeComponentStatus,
  useGrantAccess,
  useRevokeAccess,
  useUsers,
} from '../lib/hooks'
import { COMPONENT_STATUSES, ACCESS_LEVELS } from '../lib/lifecycle'
import { StatusBadge } from '../components/Badges'

export default function ComponentDetailPage() {
  const { id } = useParams()
  const { data: component, isLoading } = useComponent(id)
  const { data: users = [] } = useUsers()
  const changeStatus = useChangeComponentStatus(id)
  const grant = useGrantAccess(id)
  const revoke = useRevokeAccess(id)

  const [userId, setUserId] = useState('')
  const [level, setLevel] = useState('READ')

  if (isLoading || !component)
    return (
      <Center py="xl">
        <Loader />
      </Center>
    )

  return (
    <>
      <Group mb="lg">
        <Button component={Link} to="/components" variant="default">
          ← Components
        </Button>
        <Title order={2}>{component.name}</Title>
        <StatusBadge status={component.status} />
      </Group>

      <Grid gutter="lg">
        <Grid.Col span={{ base: 12, md: 6 }}>
          <Card withBorder padding="lg">
            <Title order={4} mb="md">
              Details
            </Title>
            <Stack>
              <Text c="dimmed">{component.description || 'No description.'}</Text>
              <Select
                label="Status"
                data={COMPONENT_STATUSES}
                value={component.status}
                disabled={changeStatus.isPending}
                onChange={(v) => v && changeStatus.mutate(v)}
              />
            </Stack>
          </Card>
        </Grid.Col>

        <Grid.Col span={{ base: 12, md: 6 }}>
          <Card withBorder padding="lg">
            <Title order={4} mb="md">
              Access
            </Title>
            <Stack>
              <Select
                label="User"
                placeholder="Select user…"
                data={users.map((u) => ({
                  value: String(u.id),
                  label: `${u.username} (${u.role})`,
                }))}
                value={userId || null}
                onChange={(v) => setUserId(v || '')}
              />
              <Select
                label="Access level"
                data={ACCESS_LEVELS}
                value={level}
                onChange={(v) => v && setLevel(v)}
              />
              <Group>
                <Button
                  disabled={!userId || grant.isPending}
                  loading={grant.isPending}
                  onClick={() =>
                    grant.mutate({ userId: Number(userId), accessLevel: level })
                  }
                >
                  Grant
                </Button>
                <Button
                  color="red"
                  variant="light"
                  disabled={!userId || revoke.isPending}
                  loading={revoke.isPending}
                  onClick={() => revoke.mutate(Number(userId))}
                >
                  Revoke
                </Button>
              </Group>
            </Stack>
          </Card>
        </Grid.Col>
      </Grid>
    </>
  )
}
