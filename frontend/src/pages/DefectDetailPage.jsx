import { useState, useEffect, useMemo } from 'react'
import { useParams, Link } from 'react-router-dom'
import {
  Group,
  Button,
  Grid,
  Card,
  Title,
  Text,
  TextInput,
  Textarea,
  Select,
  Stack,
  Center,
  Loader,
} from '@mantine/core'
import {
  useDefect,
  useDefectHistory,
  useUpdateDefect,
  useChangeStatus,
  useAssignDefect,
  useComponent,
  useUsers,
} from '../lib/hooks'
import { ALLOWED, PRIORITIES } from '../lib/lifecycle'
import { StatusBadge } from '../components/Badges'
import HistoryTimeline from '../components/HistoryTimeline'

export default function DefectDetailPage() {
  const { id } = useParams()
  const { data: defect, isLoading } = useDefect(id)
  const { data: history = [] } = useDefectHistory(id)
  const { data: users = [] } = useUsers()
  const { data: component } = useComponent(defect?.componentId)

  const update = useUpdateDefect(id)
  const changeStatus = useChangeStatus()
  const assign = useAssignDefect(id)

  const [form, setForm] = useState(null)
  useEffect(() => {
    if (defect)
      setForm({
        title: defect.title,
        description: defect.description || '',
        priority: defect.priority,
      })
  }, [defect])

  const userName = useMemo(() => {
    const map = new Map(users.map((u) => [u.id, u.username]))
    return (uid) => (uid == null ? '—' : map.get(uid) || `#${uid}`)
  }, [users])

  if (isLoading || !defect || !form)
    return (
      <Center py="xl">
        <Loader />
      </Center>
    )

  const set = (k) => (v) => setForm((f) => ({ ...f, [k]: v }))
  const dirty =
    form.title !== defect.title ||
    form.description !== (defect.description || '') ||
    form.priority !== defect.priority

  return (
    <>
      <Group mb="lg">
        <Button component={Link} to="/defects" variant="default">
          ← Board
        </Button>
        <Text ff="monospace" c="dimmed">
          {defect.defectNumber}
        </Text>
        <StatusBadge status={defect.status} />
        <Group ml="auto" gap="xs">
          {(ALLOWED[defect.status] || []).map((to) => (
            <Button
              key={to}
              variant="light"
              loading={changeStatus.isPending}
              onClick={() => changeStatus.mutate({ id: defect.id, status: to })}
            >
              → {to}
            </Button>
          ))}
        </Group>
      </Group>

      <Grid gutter="lg">
        <Grid.Col span={{ base: 12, md: 6 }}>
          <Card withBorder padding="lg">
            <Title order={4} mb="md">
              Details
            </Title>
            <Stack>
              <TextInput
                label="Title"
                value={form.title}
                onChange={(e) => set('title')(e.currentTarget.value)}
              />
              <Textarea
                label="Description"
                rows={4}
                value={form.description}
                onChange={(e) => set('description')(e.currentTarget.value)}
              />
              <Select
                label="Priority"
                data={PRIORITIES}
                value={form.priority}
                onChange={set('priority')}
              />
              <TextInput
                label="Component"
                value={component?.name || `#${defect.componentId}`}
                readOnly
                variant="filled"
              />
              <Select
                label="Assignee"
                placeholder="Unassigned"
                clearable
                data={users.map((u) => ({ value: String(u.id), label: u.username }))}
                value={defect.assigneeId ? String(defect.assigneeId) : null}
                onChange={(v) => v && assign.mutate(Number(v))}
              />
              <Button
                disabled={!dirty}
                loading={update.isPending}
                onClick={() => update.mutate(form)}
              >
                Save changes
              </Button>
            </Stack>
          </Card>
        </Grid.Col>

        <Grid.Col span={{ base: 12, md: 6 }}>
          <Card withBorder padding="lg">
            <Title order={4} mb="md">
              History
            </Title>
            <HistoryTimeline history={history} userName={userName} />
          </Card>
        </Grid.Col>
      </Grid>
    </>
  )
}
