import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Group,
  Title,
  TextInput,
  Select,
  Button,
  Card,
  Table,
  Text,
  Badge,
  Stack,
  Textarea,
  Center,
  Loader,
} from '@mantine/core'
import { useComponents, useCreateComponent } from '../lib/hooks'
import { COMPONENT_STATUSES } from '../lib/lifecycle'
import { STATUS_COLOR } from '../theme'
import Modal from '../components/Modal'

export default function ComponentsPage() {
  const [filters, setFilters] = useState({ q: '', status: '' })
  const [showCreate, setShowCreate] = useState(false)
  const { data: components = [], isLoading } = useComponents(filters)
  const nav = useNavigate()
  const upd = (k) => (v) => setFilters((f) => ({ ...f, [k]: v ?? '' }))

  return (
    <>
      <Group mb="lg" wrap="wrap">
        <Title order={2}>Components</Title>
        <Group ml="auto" gap="sm">
          <TextInput
            placeholder="Search…"
            value={filters.q}
            onChange={(e) => upd('q')(e.currentTarget.value)}
          />
          <Select
            placeholder="All status"
            clearable
            w={150}
            data={COMPONENT_STATUSES}
            value={filters.status || null}
            onChange={upd('status')}
          />
          <Button onClick={() => setShowCreate(true)}>+ New component</Button>
        </Group>
      </Group>

      <Card withBorder padding={0}>
        {isLoading ? (
          <Center py="xl">
            <Loader />
          </Center>
        ) : components.length === 0 ? (
          <Text c="dimmed" ta="center" py="xl">
            No components.
          </Text>
        ) : (
          <Table highlightOnHover>
            <Table.Thead>
              <Table.Tr>
                <Table.Th>Name</Table.Th>
                <Table.Th>Description</Table.Th>
                <Table.Th>Status</Table.Th>
              </Table.Tr>
            </Table.Thead>
            <Table.Tbody>
              {components.map((c) => (
                <Table.Tr
                  key={c.id}
                  style={{ cursor: 'pointer' }}
                  onClick={() => nav(`/components/${c.id}`)}
                >
                  <Table.Td>
                    <Text fw={500}>{c.name}</Text>
                  </Table.Td>
                  <Table.Td c="dimmed">{c.description || '—'}</Table.Td>
                  <Table.Td>
                    <Badge color={STATUS_COLOR[c.status]} variant="light">
                      {c.status}
                    </Badge>
                  </Table.Td>
                </Table.Tr>
              ))}
            </Table.Tbody>
          </Table>
        )}
      </Card>

      {showCreate && <CreateComponentModal onClose={() => setShowCreate(false)} />}
    </>
  )
}

function CreateComponentModal({ onClose }) {
  const create = useCreateComponent()
  const [form, setForm] = useState({ name: '', description: '' })
  const set = (k) => (v) => setForm((f) => ({ ...f, [k]: v }))

  return (
    <Modal
      title="New component"
      onClose={onClose}
      footer={
        <>
          <Button variant="default" onClick={onClose}>
            Cancel
          </Button>
          <Button
            loading={create.isPending}
            disabled={!form.name.trim()}
            onClick={() => create.mutate(form, { onSuccess: onClose })}
          >
            Create
          </Button>
        </>
      }
    >
      <Stack>
        <TextInput
          label="Name"
          value={form.name}
          onChange={(e) => set('name')(e.currentTarget.value)}
        />
        <Textarea
          label="Description"
          rows={3}
          value={form.description}
          onChange={(e) => set('description')(e.currentTarget.value)}
        />
      </Stack>
    </Modal>
  )
}
