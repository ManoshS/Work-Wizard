import api from './client'

const clean = (params) => {
  const out = {}
  for (const [k, v] of Object.entries(params || {})) {
    if (v !== '' && v != null) out[k] = v
  }
  return out
}

export const listComponents = (filters) =>
  api.get('/components', { params: clean(filters) }).then((r) => r.data)

export const getComponent = (id) => api.get(`/components/${id}`).then((r) => r.data)

export const createComponent = (body) => api.post('/components', body).then((r) => r.data)

export const changeComponentStatus = (id, status) =>
  api.put(`/components/${id}/status`, { status }).then((r) => r.data)

export const grantAccess = (id, userId, accessLevel) =>
  api.post(`/components/${id}/access`, { userId, accessLevel }).then((r) => r.data)

export const revokeAccess = (id, userId) =>
  api.delete(`/components/${id}/access/${userId}`).then((r) => r.data)
