import { useState } from 'react'
import {
  Group,
  Title,
  TextInput,
  Select,
  Button,
  Center,
  Loader,
  Stack,
  Textarea,
} from '@mantine/core'
import { useDefects, useComponents, useCreateDefect } from '../lib/hooks'
import { PRIORITIES, STATUSES } from '../lib/lifecycle'
import KanbanBoard from '../components/KanbanBoard'
import Modal from '../components/Modal'

const EMPTY = { number: '', status: '', priority: '' }

export default function DefectsBoardPage() {
  const [filters, setFilters] = useState(EMPTY)
  const [showCreate, setShowCreate] = useState(false)
  const { data: defects = [], isLoading } = useDefects(filters)
  const upd = (k) => (v) => setFilters((f) => ({ ...f, [k]: v ?? '' }))

  return (
    <>
      <Group mb="lg" wrap="wrap">
        <Title order={2}>Defects</Title>
        <Group ml="auto" gap="sm">
          <TextInput
            placeholder="DEF-number"
            w={130}
            value={filters.number}
            onChange={(e) => upd('number')(e.currentTarget.value)}
          />
          <Select
            placeholder="All status"
            clearable
            w={150}
            data={STATUSES}
            value={filters.status || null}
            onChange={upd('status')}
          />
          <Select
            placeholder="All priority"
            clearable
            w={150}
            data={PRIORITIES}
            value={filters.priority || null}
            onChange={upd('priority')}
          />
          <Button onClick={() => setShowCreate(true)}>+ New defect</Button>
        </Group>
      </Group>

      {isLoading ? (
        <Center py="xl">
          <Loader />
        </Center>
      ) : (
        <KanbanBoard defects={defects} />
      )}

      {showCreate && <CreateDefectModal onClose={() => setShowCreate(false)} />}
    </>
  )
}

function CreateDefectModal({ onClose }) {
  const { data: components = [] } = useComponents({ status: 'ACTIVE' })
  const create = useCreateDefect()
  const [form, setForm] = useState({
    componentId: '',
    title: '',
    description: '',
    priority: 'MEDIUM',
  })
  const set = (k) => (v) => setForm((f) => ({ ...f, [k]: v }))
  const valid = form.componentId && form.title.trim()

  function submit() {
    create.mutate(
      { ...form, componentId: Number(form.componentId) },
      { onSuccess: onClose },
    )
  }

  return (
    <Modal
      title="New defect"
      onClose={onClose}
      footer={
        <>
          <Button variant="default" onClick={onClose}>
            Cancel
          </Button>
          <Button loading={create.isPending} disabled={!valid} onClick={submit}>
            Create
          </Button>
        </>
      }
    >
      <Stack>
        <Select
          label="Component"
          placeholder="Select component…"
          data={components.map((c) => ({ value: String(c.id), label: c.name }))}
          value={form.componentId || null}
          onChange={set('componentId')}
        />
        <TextInput
          label="Title"
          value={form.title}
          onChange={(e) => set('title')(e.currentTarget.value)}
        />
        <Textarea
          label="Description"
          rows={3}
          value={form.description}
          onChange={(e) => set('description')(e.currentTarget.value)}
        />
        <Select
          label="Priority"
          data={PRIORITIES}
          value={form.priority}
          onChange={set('priority')}
        />
      </Stack>
    </Modal>
  )
}
