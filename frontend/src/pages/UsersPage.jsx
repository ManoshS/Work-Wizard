import { useState } from 'react'
import {
  Group,
  Title,
  TextInput,
  PasswordInput,
  Select,
  Button,
  Card,
  Table,
  Text,
  Badge,
  Stack,
  Center,
  Loader,
} from '@mantine/core'
import { useUsers, useCreateUser, useUpdateUser, useDeleteUser } from '../lib/hooks'
import { ROLES } from '../lib/lifecycle'
import Modal from '../components/Modal'

export default function UsersPage() {
  const [filters, setFilters] = useState({ q: '', role: '' })
  const [showCreate, setShowCreate] = useState(false)
  const { data: users = [], isLoading } = useUsers(filters)
  const update = useUpdateUser()
  const del = useDeleteUser()
  const upd = (k) => (v) => setFilters((f) => ({ ...f, [k]: v ?? '' }))

  return (
    <>
      <Group mb="lg" wrap="wrap">
        <Title order={2}>Users</Title>
        <Group ml="auto" gap="sm">
          <TextInput
            placeholder="Search…"
            value={filters.q}
            onChange={(e) => upd('q')(e.currentTarget.value)}
          />
          <Select
            placeholder="All roles"
            clearable
            w={180}
            data={ROLES}
            value={filters.role || null}
            onChange={upd('role')}
          />
          <Button onClick={() => setShowCreate(true)}>+ New user</Button>
        </Group>
      </Group>

      <Card withBorder padding={0}>
        {isLoading ? (
          <Center py="xl">
            <Loader />
          </Center>
        ) : users.length === 0 ? (
          <Text c="dimmed" ta="center" py="xl">
            No users.
          </Text>
        ) : (
          <Table highlightOnHover>
            <Table.Thead>
              <Table.Tr>
                <Table.Th>Username</Table.Th>
                <Table.Th>Email</Table.Th>
                <Table.Th>Role</Table.Th>
                <Table.Th>Active</Table.Th>
                <Table.Th />
              </Table.Tr>
            </Table.Thead>
            <Table.Tbody>
              {users.map((u) => (
                <Table.Tr key={u.id}>
                  <Table.Td>
                    <Text fw={500}>{u.username}</Text>
                  </Table.Td>
                  <Table.Td c="dimmed">{u.email}</Table.Td>
                  <Table.Td>
                    <Select
                      w={180}
                      data={ROLES}
                      value={u.role}
                      onChange={(v) =>
                        v && update.mutate({ id: u.id, body: { role: v } })
                      }
                    />
                  </Table.Td>
                  <Table.Td>
                    <Badge color={u.active ? 'teal' : 'gray'} variant="light">
                      {u.active ? 'Active' : 'Inactive'}
                    </Badge>
                  </Table.Td>
                  <Table.Td ta="right">
                    {u.active ? (
                      <Button
                        size="xs"
                        color="red"
                        variant="light"
                        loading={del.isPending}
                        onClick={() => del.mutate(u.id)}
                      >
                        Deactivate
                      </Button>
                    ) : (
                      <Button
                        size="xs"
                        variant="default"
                        loading={update.isPending}
                        onClick={() =>
                          update.mutate({ id: u.id, body: { active: true } })
                        }
                      >
                        Reactivate
                      </Button>
                    )}
                  </Table.Td>
                </Table.Tr>
              ))}
            </Table.Tbody>
          </Table>
        )}
      </Card>

      {showCreate && <CreateUserModal onClose={() => setShowCreate(false)} />}
    </>
  )
}

function CreateUserModal({ onClose }) {
  const create = useCreateUser()
  const [form, setForm] = useState({
    username: '',
    email: '',
    password: '',
    role: 'DEVELOPER',
  })
  const set = (k) => (v) => setForm((f) => ({ ...f, [k]: v }))
  const valid = form.username.trim() && form.email.trim() && form.password

  return (
    <Modal
      title="New user"
      onClose={onClose}
      footer={
        <>
          <Button variant="default" onClick={onClose}>
            Cancel
          </Button>
          <Button
            loading={create.isPending}
            disabled={!valid}
            onClick={() => create.mutate(form, { onSuccess: onClose })}
          >
            Create
          </Button>
        </>
      }
    >
      <Stack>
        <TextInput
          label="Username"
          value={form.username}
          onChange={(e) => set('username')(e.currentTarget.value)}
        />
        <TextInput
          label="Email"
          type="email"
          value={form.email}
          onChange={(e) => set('email')(e.currentTarget.value)}
        />
        <PasswordInput
          label="Password"
          value={form.password}
          onChange={(e) => set('password')(e.currentTarget.value)}
        />
        <Select
          label="Role"
          data={ROLES}
          value={form.role}
          onChange={(v) => v && set('role')(v)}
        />
      </Stack>
    </Modal>
  )
}
