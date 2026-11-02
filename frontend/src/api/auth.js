import api, { setToken, clearToken, getToken } from './client'

// Decode a JWT payload (base64url) without a library. We only read sub/role/exp
// for UX — the server remains the source of truth and rejects forged tokens.
export function decodeToken(token) {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    const json = JSON.parse(atob(payload))
    return { username: json.sub, role: json.role, exp: json.exp }
  } catch {
    return null
  }
}

export function currentUserFromStorage() {
  const token = getToken()
  if (!token) return null
  const u = decodeToken(token)
  if (!u || (u.exp && u.exp * 1000 < Date.now())) {
    clearToken()
    return null
  }
  return u
}

export async function login(username, password) {
  const { data } = await api.post('/auth/login', { username, password })
  setToken(data.token)
  return decodeToken(data.token)
}

export async function refresh() {
  const { data } = await api.post('/auth/refresh')
  setToken(data.token)
  return decodeToken(data.token)
}

export { clearToken }
