import api from './client'

const clean = (params) => {
  const out = {}
  for (const [k, v] of Object.entries(params || {})) {
    if (v !== '' && v != null) out[k] = v
  }
  return out
}

export const listDefects = (filters) =>
  api.get('/defects', { params: clean(filters) }).then((r) => r.data)

export const assignedToMe = () => api.get('/defects/assigned-to-me').then((r) => r.data)

export const getDefect = (id) => api.get(`/defects/${id}`).then((r) => r.data)

export const createDefect = (body) => api.post('/defects', body).then((r) => r.data)

export const updateDefect = (id, body) => api.put(`/defects/${id}`, body).then((r) => r.data)

export const changeDefectStatus = (id, status) =>
  api.put(`/defects/${id}/status`, { status }).then((r) => r.data)

export const assignDefect = (id, assigneeId) =>
  api.put(`/defects/${id}/assignee`, { assigneeId }).then((r) => r.data)

export const defectHistory = (id) => api.get(`/defects/${id}/history`).then((r) => r.data)
