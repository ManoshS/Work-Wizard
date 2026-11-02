import api from './client'

const clean = (params) => {
  const out = {}
  for (const [k, v] of Object.entries(params || {})) {
    if (v !== '' && v != null) out[k] = v
  }
  return out
}

export const listUsers = (filters) =>
  api.get('/users', { params: clean(filters) }).then((r) => r.data)

export const getUser = (id) => api.get(`/users/${id}`).then((r) => r.data)

export const createUser = (body) => api.post('/users', body).then((r) => r.data)

export const updateUser = (id, body) => api.put(`/users/${id}`, body).then((r) => r.data)

export const deleteUser = (id) => api.delete(`/users/${id}`).then((r) => r.data)
