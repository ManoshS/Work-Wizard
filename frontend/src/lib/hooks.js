import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { toast } from 'sonner'
import * as defectsApi from '../api/defects'
import * as componentsApi from '../api/components'
import * as usersApi from '../api/users'
import * as reportsApi from '../api/reports'

/* ---------- defects ---------- */
export const useDefects = (filters) =>
  useQuery({ queryKey: ['defects', filters], queryFn: () => defectsApi.listDefects(filters) })

export const useAssignedToMe = () =>
  useQuery({ queryKey: ['defects', 'assigned-to-me'], queryFn: defectsApi.assignedToMe })

export const useDefect = (id) =>
  useQuery({ queryKey: ['defect', id], queryFn: () => defectsApi.getDefect(id), enabled: !!id })

export const useDefectHistory = (id) =>
  useQuery({ queryKey: ['defect', id, 'history'], queryFn: () => defectsApi.defectHistory(id), enabled: !!id })

export function useCreateDefect() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: defectsApi.createDefect,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['defects'] })
      toast.success('Defect created')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useUpdateDefect(id) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (body) => defectsApi.updateDefect(id, body),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['defect', id] })
      qc.invalidateQueries({ queryKey: ['defects'] })
      toast.success('Saved')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useAssignDefect(id) {
  const qc = useQueryClient()
  return useMutation({
    // Server may auto-advance NEW->ASSIGNED, so refetch the defect after assign.
    mutationFn: (assigneeId) => defectsApi.assignDefect(id, assigneeId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['defect', id] })
      qc.invalidateQueries({ queryKey: ['defects'] })
      toast.success('Assignee updated')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

// Optimistic status change used by both the board and the detail page.
// Rolls back every ['defects'] cache entry on error (covers the 400 race).
export function useChangeStatus() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, status }) => defectsApi.changeDefectStatus(id, status),
    onMutate: async ({ id, status }) => {
      await qc.cancelQueries({ queryKey: ['defects'] })
      const snapshots = qc.getQueriesData({ queryKey: ['defects'] })
      for (const [key, list] of snapshots) {
        if (Array.isArray(list)) {
          qc.setQueryData(key, list.map((d) => (d.id === id ? { ...d, status } : d)))
        }
      }
      return { snapshots }
    },
    onError: (e, _vars, ctx) => {
      ctx?.snapshots?.forEach(([key, data]) => qc.setQueryData(key, data))
      toast.error(e.userMessage)
    },
    onSettled: (_data, _e, vars) => {
      qc.invalidateQueries({ queryKey: ['defects'] })
      qc.invalidateQueries({ queryKey: ['defect', vars.id] })
    },
  })
}

/* ---------- components ---------- */
export const useComponents = (filters) =>
  useQuery({ queryKey: ['components', filters], queryFn: () => componentsApi.listComponents(filters) })

export const useComponent = (id) =>
  useQuery({ queryKey: ['component', id], queryFn: () => componentsApi.getComponent(id), enabled: !!id })

export function useCreateComponent() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: componentsApi.createComponent,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['components'] })
      toast.success('Component created')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useChangeComponentStatus(id) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (status) => componentsApi.changeComponentStatus(id, status),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['component', id] })
      qc.invalidateQueries({ queryKey: ['components'] })
      toast.success('Status updated')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useGrantAccess(id) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ userId, accessLevel }) => componentsApi.grantAccess(id, userId, accessLevel),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['component', id] })
      toast.success('Access granted')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useRevokeAccess(id) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (userId) => componentsApi.revokeAccess(id, userId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['component', id] })
      toast.success('Access revoked')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

/* ---------- users ---------- */
export const useUsers = (filters) =>
  useQuery({ queryKey: ['users', filters], queryFn: () => usersApi.listUsers(filters) })

export function useCreateUser() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: usersApi.createUser,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['users'] })
      toast.success('User created')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useUpdateUser() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, body }) => usersApi.updateUser(id, body),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['users'] })
      toast.success('User updated')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

export function useDeleteUser() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: usersApi.deleteUser,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['users'] })
      toast.success('User deactivated')
    },
    onError: (e) => toast.error(e.userMessage),
  })
}

/* ---------- reports ---------- */
export const useDefectReport = (groupBy, component) =>
  useQuery({ queryKey: ['report', groupBy, component], queryFn: () => reportsApi.defectReport(groupBy, component) })
