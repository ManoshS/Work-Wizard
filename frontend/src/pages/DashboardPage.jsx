import {
  Group,
  Title,
  Button,
  SimpleGrid,
  Card,
  Text,
  Progress,
  Table,
  Stack,
  Anchor,
} from '@mantine/core'
import { Link } from 'react-router-dom'
import { toast } from 'sonner'
import { useDefectReport, useAssignedToMe } from '../lib/hooks'
import { useAuth } from '../auth/AuthContext'
import { PriorityBadge, StatusBadge } from '../components/Badges'

function BarWidget({ title, data }) {
  const entries = Object.entries(data || {})
  const max = Math.max(1, ...entries.map(([, v]) => v))
  return (
    <Card withBorder padding="lg">
      <Title order={4} mb="md">
        {title}
      </Title>
      {entries.length === 0 ? (
        <Text c="dimmed" ta="center" py="md">
          No data.
        </Text>
      ) : (
        <Stack gap="sm">
          {entries.map(([label, value]) => (
            <div key={label}>
              <Group justify="space-between" mb={4}>
                <Text size="sm">{label}</Text>
                <Text size="sm" fw={600}>
                  {value}
                </Text>
              </Group>
              <Progress value={(value / max) * 100} size="md" radius="sm" />
            </div>
          ))}
        </Stack>
      )}
    </Card>
  )
}

export default function DashboardPage() {
  const { refresh } = useAuth()
  const byStatus = useDefectReport('status')
  const byPriority = useDefectReport('priority')
  const byComponent = useDefectReport('component')
  const { data: mine = [] } = useAssignedToMe()

  async function doRefresh() {
    try {
      await refresh()
      toast.success('Session refreshed')
    } catch (e) {
      toast.error(e.userMessage || 'Refresh failed')
    }
  }

  return (
    <>
      <Group mb="lg">
        <Title order={2}>Dashboard</Title>
        <Button ml="auto" variant="default" onClick={doRefresh}>
          Refresh session
        </Button>
      </Group>

      <SimpleGrid cols={{ base: 1, md: 3 }} spacing="lg">
        <BarWidget title="Defects by status" data={byStatus.data} />
        <BarWidget title="Defects by priority" data={byPriority.data} />
        <BarWidget title="Defects by component" data={byComponent.data} />
      </SimpleGrid>

      <Card withBorder padding="lg" mt="lg">
        <Title order={4} mb="md">
          Assigned to me
        </Title>
        {mine.length === 0 ? (
          <Text c="dimmed" ta="center" py="md">
            Nothing assigned to you.
          </Text>
        ) : (
          <Table highlightOnHover>
            <Table.Thead>
              <Table.Tr>
                <Table.Th>#</Table.Th>
                <Table.Th>Title</Table.Th>
                <Table.Th>Priority</Table.Th>
                <Table.Th>Status</Table.Th>
              </Table.Tr>
            </Table.Thead>
            <Table.Tbody>
              {mine.map((d) => (
                <Table.Tr key={d.id}>
                  <Table.Td>
                    <Anchor component={Link} to={`/defects/${d.id}`} ff="monospace">
                      {d.defectNumber}
                    </Anchor>
                  </Table.Td>
                  <Table.Td>{d.title}</Table.Td>
                  <Table.Td>
                    <PriorityBadge priority={d.priority} />
                  </Table.Td>
                  <Table.Td>
                    <StatusBadge status={d.status} />
                  </Table.Td>
                </Table.Tr>
              ))}
            </Table.Tbody>
          </Table>
        )}
      </Card>
    </>
  )
}
