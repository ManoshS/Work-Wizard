import axios from 'axios'

export const TOKEN_KEY = 'dts_token'

export const getToken = () => localStorage.getItem(TOKEN_KEY)
export const setToken = (t) => localStorage.setItem(TOKEN_KEY, t)
export const clearToken = () => localStorage.removeItem(TOKEN_KEY)

const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Unwrap the backend {error, message} shape into err.userMessage, and on 401
// drop the session so the app redirects to /login.
api.interceptors.response.use(
  (res) => res,
  (err) => {
    const data = err.response?.data
    err.userMessage = data?.message || data?.error || err.message || 'Request failed'
    if (err.response?.status === 401) {
      clearToken()
      if (location.pathname !== '/login') location.assign('/login')
    }
    return Promise.reject(err)
  },
)

export default api
